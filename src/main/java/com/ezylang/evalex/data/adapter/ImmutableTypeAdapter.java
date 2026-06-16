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

import com.ezylang.evalex.data.adapter.context.MethodAdapterContext;
import com.ezylang.evalex.data.adapter.context.PropertyAdapterContext;
import com.ezylang.evalex.parser.ParseException;
import com.ezylang.evalex.parser.solvables.Solvable;

public interface ImmutableTypeAdapter<T> extends TypeAdapter<T> {

  default Solvable resolveConstantProperty(PropertyAdapterContext<T> context)
      throws ParseException {
    return null;
  }

  default Solvable resolveConstantFunction(MethodAdapterContext<T> context) throws ParseException {
    return null;
  }
}
