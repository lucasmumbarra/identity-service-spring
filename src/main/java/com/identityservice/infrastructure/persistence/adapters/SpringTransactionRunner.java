package com.identityservice.infrastructure.persistence.adapters;

import com.identityservice.domain.ports.TransactionRunner;
import java.util.concurrent.Callable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class SpringTransactionRunner implements TransactionRunner {
  private final TransactionTemplate tx;

  public SpringTransactionRunner(TransactionTemplate tx) {
    this.tx = tx;
  }

  @Override
  public <T> T run(Callable<T> fn) {
    return tx.execute(status -> {
      try {
        return fn.call();
      } catch (RuntimeException e) {
        throw e;
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    });
  }
}

