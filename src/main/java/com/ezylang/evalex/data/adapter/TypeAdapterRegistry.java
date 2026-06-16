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
package com.ezylang.evalex.data.adapter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class TypeAdapterRegistry {

  private final Map<Class<?>, TypeAdapter<?>> adapters;

  private final ClassValue<TypeAdapter<?>> cache = new ClassValue<>() {
    @Override
    protected TypeAdapter<?> computeValue(@NotNull Class<?> type) {
      for (Class<?> c = type; c != null; c = c.getSuperclass()) {
        TypeAdapter<?> a = adapters.get(c);
        if (a != null) return a;
        for (Class<?> iface : c.getInterfaces()) {
          a = adapters.get(iface);
          if (a != null) return a;
        }
      }
      return null;
    }
  };

  public static Builder builder() {
    return new Builder();
  }

  public static Builder builder(TypeAdapterRegistry registry) {
    return new Builder(registry);
  }

  @SuppressWarnings("unchecked")
  public <T> TypeAdapter<T> find(Class<T> type) {
    return (TypeAdapter<T>) cache.get(type);
  }

  @NoArgsConstructor
  public static final class Builder {
    private final Map<Class<?>, TypeAdapter<?>> adapters = new HashMap<>();

    private Builder(TypeAdapterRegistry registry) {
      this.adapters.putAll(registry.adapters);
    }

    public Builder addAdapter(Class<?> cls, TypeAdapter<?> adapter) {
      this.adapters.put(cls, adapter);
      return this;
    }

    public TypeAdapterRegistry build() {
      return new TypeAdapterRegistry(Collections.unmodifiableMap(this.adapters));
    }
  }
}
