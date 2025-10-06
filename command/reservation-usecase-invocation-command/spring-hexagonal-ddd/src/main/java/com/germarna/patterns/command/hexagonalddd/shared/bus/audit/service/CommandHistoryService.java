package com.germarna.patterns.command.hexagonalddd.shared.bus.audit.service;

import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.model.CommandRecord;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.locks.ReentrantLock;

public class CommandHistoryService {
    private final Deque<CommandRecord> buffer;
    private final int maxSize;
    private final ReentrantLock lock = new ReentrantLock();

    public CommandHistoryService() { this(500); }

    public CommandHistoryService(int maxSize) {
        this.maxSize = Math.max(10, maxSize);
        this.buffer = new ArrayDeque<>(this.maxSize);
    }

    public void add(CommandRecord record) {
        lock.lock();
        try {
            if (buffer.size() == maxSize) buffer.removeFirst();
            buffer.addLast(record);
        } finally {
            lock.unlock();
        }
    }

    public Deque<CommandRecord> snapshot() {
        lock.lock();
        try {
            return new ArrayDeque<>(buffer);
        } finally {
            lock.unlock();
        }
    }
}
