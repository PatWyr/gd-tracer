# GD-Tracer
### Description
This is a simple tracer for GD and MuServer, it allows you to trace the path of a request with usage of MuServer and OKHttpClient but also you can set it up for a queue system / or any other.

### Table of contents
- [Description](#description)
- [Table of contents](#table-of-contents)
- [Prerequisites](#prerequisites)
- [Idea](#idea)
- [How to use](#how-to-use)

### Prerequisites
- at least Java 25
- MuServer
- OKHttpClient

### Idea

Currently, there is no easy way to trace the request, but it is possible to do it with MuServer and OKHttpClient.
This lib is designed to use ScopeValues to trace the request, it allows setting up OKHttpClient to automatically pin trace values to the request and MuHandler to unpack it and pin it to the thread executing the business logic.

IMPORTANT: This lib is designed to use ScopeValues, it is not designed to use ThreadLocals, due to that it needs to be working with services with Java at least 25 (first stable version of ScopeValues). It is the downside of this lib that it is not possible to use it with lower Java as Virtual Threads are not supporting ThreadLocals also ThreadLocals will be slowly replaced by ScopeValues.

# How to use
## Supported trace types

Lib currently supports 2 types of trace:
- **TRACE_ID** - (Default one) https://www.w3.org/TR/trace-context/ This trace is in format: 00-7ba3c98bcb134e7a8d91b6beae99a2dc-ae7cadc0d197434d-01. Where 7ba3c98bcb134e7a8d91b6beae99a2dc is trace id (main trace to follow through), ae7cadc0d197434d is span id (it changes when we enter another scope or another service) and 01 is trace flags.
- **UUID** - very simple UUID which follows through service.


## Use MuServer and OKHttpClient to trace the request.

First, we need to add the TraceHandler to MuServer handlers like this. 
TraceHandler needs to be set up for each new handler in muServer as it works as a pass-through proxy.
It takes existing trace id from the header (**TRACE_ID_HEADER**) and puts it to the scope values OR creates new trace id and puts it to the scope values.
```java
    MuServer server = httpServer()
        .addHandler(new TraceHandler(new LoggingHandler()))
        .start();
```
Next we need to set up OkHttpClient. SupplyTraceOkHttp takes the scope values and puts them to the request headers or creates a new trace id and puts it to the request headers.
```java
     var client = new OkHttpClient.Builder()
        .addInterceptor(new SupplyTraceOkHttp() {})
        .build();
```
This setup should be enough to trace the request.

## Advanced usage 
Read before you use it. Previously we have covered very basic usage without multithreading. Unfortunately, ScopeValues are not propagated to the child threads and we need to cover it ourselves.
Now we will cover how to use it with multithreading, but bear in mind that you may lose the trace if you do not follow the rules.

### TraceExecutorService
TraceExecutorService is a wrapper around ExecutorService that allows tracing the request.
It is possible to use it with any ExecutorService. It implements the ExecutorService interface and wraps every method with scope.
Example:
```java
private final static TraceExecutor singleTraceExecutor = new TraceExecutor(Executors.newSingleThreadExecutor());
private final static TraceExecutor multiTraceExecutor = new TraceExecutor(Executors.newFixedThreadPool(10));
private final static TraceExecutor virtualTraceExecutor = new TraceExecutor(Executors.newVirtualThreadPerTaskExecutor());
void runScopeWithTraceExecutor() throws InterruptedException {
    singleTraceExecutor.execute(() -> {
        System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
    });
    multiTraceExecutor.execute(() -> {
        System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
    });
    virtualTraceExecutor.execute(() -> {
        System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
    });
}
```

This will create a new trace id or existing one and put it to the scope values.

Next we will cover how to pass the scope values to the child threads.

In TraceExecutor there are methods to propagate the scope values to the child threads. But you also can use classic ExecutorService methods they should also work.
Example:
```java
private final static TraceExecutor singleTraceExecutor = new TraceExecutor(Executors.newSingleThreadExecutor());
private final static TraceExecutor multiTraceExecutor = new TraceExecutor(Executors.newFixedThreadPool(10));
private final static TraceExecutor virtualTraceExecutor = new TraceExecutor(Executors.newVirtualThreadPerTaskExecutor());
void runScopeWithTraceExecutor() throws InterruptedException {
    singleTraceExecutor.execute(() -> {
        System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
        virtualTraceExecutor.execute(TraceContext.supplyTrace(), () -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            multiTraceExecutor.execute(TraceContext.supplyTrace(), () -> {
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            });
        });
    });
}
```
Or 
```java
private final static TraceExecutor singleTraceExecutor = new TraceExecutor(Executors.newSingleThreadExecutor());
private final static TraceExecutor multiTraceExecutor = new TraceExecutor(Executors.newFixedThreadPool(10));
private final static TraceExecutor virtualTraceExecutor = new TraceExecutor(Executors.newVirtualThreadPerTaskExecutor());

void runScopeWithTraceExecutor() throws InterruptedException {
    singleTraceExecutor.execute(() -> {
        System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
        virtualTraceExecutor.execute(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            multiTraceExecutor.execute(() -> {
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            });
        });
    });
}
```
Those should be used if you want to pass the scope values to the child threads.
To get trace id in your logger, use
```java
TraceContext.supplyTrace();
```

### What to avoid
```java
private final static ExecutorService executorService = Executors.newSingleThreadExecutor();
public void run() {
    TraceContext.staticRunWithTrace(() -> {
        executorService.submit(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            assertEquals(TraceContext.UNKNOWN_TRACE_ID, TraceContext.supplyTrace());
        });
    });
}
```
Here we are losing the trace id (plain executor service will lose trace) as we are changing scope, with running in another thread. We need to use TraceExecutor or somehow manually propagate the scope values.


