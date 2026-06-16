/*
  Copyright 2012-2026 Udo Klimaschewski

  Licensed under the Apache License, Version 2.0 (the "License");
  you may not use this file except in compliance with the License.
  You may obtain a copy of the License at

      http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing, software
  distributed under the License is distributed on an "AS IS" BASIS,
  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
  See the License for the specific language governing permissions and
  limitations under the License.
*/
package com.ezylang.evalex.data.util;

import com.ezylang.evalex.Expression;
import com.ezylang.evalex.config.ExpressionConfiguration;
import com.ezylang.evalex.data.EvaluationValue;
import java.util.*;
import org.jetbrains.annotations.NotNull;

public class LazyMapWrapper extends AbstractMap<String, EvaluationValue> {
  private final Map<?, ?> delegate;
  private final ExpressionConfiguration context;

  public LazyMapWrapper(Map<?, ?> delegate, ExpressionConfiguration context) {
    this.delegate = delegate;
    this.context = context;
  }

  @Override
  public EvaluationValue get(Object key) {
    Object raw = delegate.get(key);
    if (raw == null) return null;
    return Expression.convertValue(raw, context);
  }

  @Override
  public boolean containsKey(Object key) {
    return delegate.containsKey(key);
  }

  @Override
  public int size() {
    return delegate.size();
  }

  @Override
  public @NotNull Set<Entry<String, EvaluationValue>> entrySet() {
    return new AbstractSet<>() {
      @Override
      public @NotNull Iterator<Entry<String, EvaluationValue>> iterator() {
        var it = delegate.entrySet().iterator();
        return new Iterator<>() {
          @Override
          public boolean hasNext() {
            return it.hasNext();
          }

          @Override
          public Entry<String, EvaluationValue> next() {
            var e = it.next();
            return Map.entry(
                String.valueOf(e.getKey()), Expression.convertValue(e.getValue(), context));
          }
        };
      }

      @Override
      public int size() {
        return delegate.size();
      }
    };
  }

  @Override
  public String toString() {
    return "LazyMapWrapper{" + this.delegate + "}";
  }
}
