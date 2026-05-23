package com.executor;

import com.trace.TraceContext;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;


public class TraceExecutor implements ExecutorService {
    private final ExecutorService delegate;

    public TraceExecutor(ExecutorService delegate) {
        this.delegate = delegate;
    }

    public void execute(String traceId, Runnable command) {
        delegate.execute(() -> TraceContext.staticRunWithTrace(traceId, command));
    }

    public void executeWithTrace(Runnable command) {
        var traceId = TraceContext.supplyTraceOrCreateNew();
        delegate.execute(() -> TraceContext.staticRunWithTrace(traceId, command));
    }

    public <T> Future<T> submit(String traceId, Callable<T> task) {
        return delegate.submit(() -> TraceContext.staticCallWithTrace(traceId, task::call));
    }

    public <T> Future<T> submit(String traceId, Runnable task, T result) {
        return delegate.submit(() -> TraceContext.staticRunWithTrace(traceId, task), result);
    }

    public Future<?> submit(String traceId, Runnable task) {
        return delegate.submit(() -> TraceContext.staticRunWithTrace(traceId, task));
    }

    public <T> List<Future<T>> invokeAll(String traceId, Collection<? extends Callable<T>> tasks) throws InterruptedException {
        return delegate.invokeAll(TraceContext.staticCallWithTrace(traceId, () -> tasks));
    }

    public <T> List<Future<T>> invokeAll(String traceId, Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) throws InterruptedException {
        return delegate.invokeAll(TraceContext.staticCallWithTrace(traceId, () -> tasks), timeout, unit);
    }

    public <T> T invokeAny(String traceId, Collection<? extends Callable<T>> tasks) throws InterruptedException, ExecutionException {
        return delegate.invokeAny(TraceContext.staticCallWithTrace(traceId, () -> tasks));
    }

    public <T> T invokeAny(String traceId, Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        return delegate.invokeAny(TraceContext.staticCallWithTrace(traceId, () -> tasks), timeout, unit);
    }

    @Override
    public void shutdown() {
        delegate.shutdown();
    }

    @Override
    public List<Runnable> shutdownNow() {
        return delegate.shutdownNow();
    }

    @Override
    public boolean isShutdown() {
        return delegate.isShutdown();
    }

    @Override
    public boolean isTerminated() {
        return delegate.isTerminated();
    }

    @Override
    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        return delegate.awaitTermination(timeout, unit);
    }

    @Override
    public <T> Future<T> submit(Callable<T> task) {
        var traceId = TraceContext.supplyTraceOrCreateNew();
        return delegate.submit(() -> TraceContext.staticCallWithTrace(traceId, (task::call)));
    }

    @Override
    public <T> Future<T> submit(Runnable task, T result) {
        var traceId = TraceContext.supplyTraceOrCreateNew();
        return delegate.submit(() -> TraceContext.staticRunWithTrace(traceId, task), result);
    }

    @Override
    public Future<?> submit(Runnable task) {
        var traceId = TraceContext.supplyTraceOrCreateNew();
        return delegate.submit(() -> TraceContext.staticRunWithTrace(traceId, task));
    }

    @Override
    public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks) throws InterruptedException {
        var traceId = TraceContext.supplyTraceOrCreateNew();
        return delegate.invokeAll(TraceContext.staticCallWithTrace(traceId, () -> tasks));
    }

    @Override
    public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) throws InterruptedException {
        var traceId = TraceContext.supplyTraceOrCreateNew();
        return delegate.invokeAll(TraceContext.staticCallWithTrace(traceId, () -> tasks), timeout, unit);
    }

    @Override
    public <T> T invokeAny(Collection<? extends Callable<T>> tasks) throws InterruptedException, ExecutionException {
        var traceId = TraceContext.supplyTraceOrCreateNew();
        return delegate.invokeAny(TraceContext.staticCallWithTrace(traceId, () -> tasks));
    }

    @Override
    public <T> T invokeAny(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        var traceId = TraceContext.supplyTraceOrCreateNew();
        return delegate.invokeAny(TraceContext.staticCallWithTrace(traceId, () -> tasks), timeout, unit);
    }

    @Override
    public void close() {
        ExecutorService.super.close();
    }

    @Override
    public void execute(Runnable command) {
        var traceId = TraceContext.supplyTraceOrCreateNew();
        delegate.execute(() -> TraceContext.staticRunWithTrace(traceId, command));
    }
}
