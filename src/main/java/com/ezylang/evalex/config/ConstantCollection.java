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

import com.ezylang.evalex.data.EvaluationValue;
import java.util.*;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class ConstantCollection implements Map<String, EvaluationValue> {

  private final Map<String, EvaluationValue> constants;

  public static Builder builder() {
    return builder(() -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
  }

  public static Builder builder(ConstantCollection collection) {
    return builder(collection, () -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
  }

  public static Builder builder(Supplier<Map<String, EvaluationValue>> mapSupplier) {
    return new Builder(mapSupplier);
  }

  public static Builder builder(
      ConstantCollection collection, Supplier<Map<String, EvaluationValue>> mapSupplier) {
    return new Builder(collection, mapSupplier);
  }

  @Override
  public int size() {
    return this.constants.size();
  }

  @Override
  public boolean isEmpty() {
    return this.constants.isEmpty();
  }

  @Override
  public boolean containsKey(Object key) {
    return this.constants.containsKey(key);
  }

  @Override
  public boolean containsValue(Object value) {
    return this.constants.containsValue(value);
  }

  @Override
  public EvaluationValue get(Object key) {
    return this.constants.get(key);
  }

  @Override
  public @Nullable EvaluationValue put(String key, EvaluationValue value) {
    return null;
  }

  @Override
  public EvaluationValue remove(Object key) {
    return null;
  }

  @Override
  public void putAll(@NotNull Map<? extends String, ? extends EvaluationValue> m) {}

  @Override
  public void clear() {}

  @Override
  public @NotNull Set<String> keySet() {
    return Collections.unmodifiableSet(this.constants.keySet());
  }

  @Override
  public @NotNull Collection<EvaluationValue> values() {
    return Collections.unmodifiableCollection(this.constants.values());
  }

  @Override
  public @NotNull Set<Entry<String, EvaluationValue>> entrySet() {
    return Collections.unmodifiableSet(this.constants.entrySet());
  }

  public static class Builder {

    private final Map<String, EvaluationValue> constants;

    private Builder(Supplier<Map<String, EvaluationValue>> mapSupplier) {
      this.constants = mapSupplier.get();
    }

    private Builder(
        ConstantCollection collection, Supplier<Map<String, EvaluationValue>> mapSupplier) {
      this(mapSupplier);
      this.constants.putAll(collection.constants);
    }

    public Builder addConstant(String name, EvaluationValue value) {
      this.constants.put(name, value);
      return this;
    }

    public Builder addConstants(Map<String, EvaluationValue> constants) {
      this.constants.putAll(constants);
      return this;
    }

    public ConstantCollection build() {
      return new ConstantCollection(Collections.unmodifiableMap(this.constants));
    }
  }
}
