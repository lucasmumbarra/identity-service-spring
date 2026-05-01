package com.identityservice.domain.ports;

import java.util.concurrent.Callable;

public interface TransactionRunner {
  <T> T run(Callable<T> fn);
}

