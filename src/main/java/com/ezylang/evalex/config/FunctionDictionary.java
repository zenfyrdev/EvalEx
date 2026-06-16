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

import com.ezylang.evalex.functions.FunctionIfc;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class FunctionDictionary {

  private final Map<String, FunctionIfc> functions;

  public static Builder builder() {
    return builder(() -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
  }

  public static Builder builder(FunctionDictionary dictionary) {
    return builder(dictionary, () -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
  }

  public static Builder builder(Supplier<Map<String, FunctionIfc>> mapSupplier) {
    return new Builder(mapSupplier);
  }

  public static Builder builder(
      FunctionDictionary dictionary, Supplier<Map<String, FunctionIfc>> mapSupplier) {
    return new Builder(dictionary, mapSupplier);
  }

  public boolean hasFunction(String functionName) {
    return this.functions.containsKey(functionName);
  }

  public FunctionIfc getFunction(String functionName) {
    return this.functions.get(functionName);
  }

  public static final class Builder {
    private final Map<String, FunctionIfc> functions;

    private Builder(Supplier<Map<String, FunctionIfc>> mapSupplier) {
      this.functions = mapSupplier.get();
    }

    private Builder(FunctionDictionary dictionary, Supplier<Map<String, FunctionIfc>> mapSupplier) {
      this(mapSupplier);
      this.functions.putAll(dictionary.functions);
    }

    public Builder addFunction(String functionName, FunctionIfc function) {
      this.functions.put(functionName, function);
      return this;
    }

    public FunctionDictionary build() {
      return new FunctionDictionary(Collections.unmodifiableMap(this.functions));
    }
  }
}
