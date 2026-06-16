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
package com.ezylang.evalex.config;

import com.ezylang.evalex.operators.OperatorIfc;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class OperatorDictionary {

  private final Map<String, OperatorIfc> prefixOperators;
  private final Map<String, OperatorIfc> postfixOperators;
  private final Map<String, OperatorIfc> infixOperators;

  public static Builder builder() {
    return builder(() -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
  }

  public static Builder builder(OperatorDictionary dictionary) {
    return builder(dictionary, () -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
  }

  public static Builder builder(Supplier<Map<String, OperatorIfc>> mapSupplier) {
    return new Builder(mapSupplier);
  }

  public static Builder builder(
      OperatorDictionary dictionary, Supplier<Map<String, OperatorIfc>> mapSupplier) {
    return new Builder(dictionary, mapSupplier);
  }

  public boolean hasPrefixOperator(String operatorString) {
    return this.prefixOperators.containsKey(operatorString);
  }

  public boolean hasPostfixOperator(String operatorString) {
    return this.postfixOperators.containsKey(operatorString);
  }

  public boolean hasInfixOperator(String operatorString) {
    return this.infixOperators.containsKey(operatorString);
  }

  public OperatorIfc getPrefixOperator(String operatorString) {
    return this.prefixOperators.get(operatorString);
  }

  public OperatorIfc getPostfixOperator(String operatorString) {
    return this.postfixOperators.get(operatorString);
  }

  public OperatorIfc getInfixOperator(String operatorString) {
    return this.infixOperators.get(operatorString);
  }

  public static final class Builder {
    private final Map<String, OperatorIfc> prefixOperators;
    private final Map<String, OperatorIfc> postfixOperators;
    private final Map<String, OperatorIfc> infixOperators;

    private Builder(Supplier<Map<String, OperatorIfc>> mapSupplier) {
      this.prefixOperators = mapSupplier.get();
      this.postfixOperators = mapSupplier.get();
      this.infixOperators = mapSupplier.get();
    }

    private Builder(OperatorDictionary dictionary, Supplier<Map<String, OperatorIfc>> mapSupplier) {
      this(mapSupplier);
      this.prefixOperators.putAll(dictionary.prefixOperators);
      this.postfixOperators.putAll(dictionary.postfixOperators);
      this.infixOperators.putAll(dictionary.infixOperators);
    }

    public Builder addOperator(String operatorString, OperatorIfc operator) {
      if (operator.isPrefix()) {
        prefixOperators.put(operatorString, operator);
      } else if (operator.isPostfix()) {
        postfixOperators.put(operatorString, operator);
      } else {
        infixOperators.put(operatorString, operator);
      }
      return this;
    }

    public OperatorDictionary build() {
      return new OperatorDictionary(
          Collections.unmodifiableMap(this.prefixOperators),
          Collections.unmodifiableMap(this.postfixOperators),
          Collections.unmodifiableMap(this.infixOperators));
    }
  }
}
