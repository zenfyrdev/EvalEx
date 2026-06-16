/*
  Copyright 2012-2023 Udo Klimaschewski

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
package com.ezylang.evalex.data.conversion;

import com.ezylang.evalex.config.ExpressionConfiguration;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.data.util.LazyArrayWrapper;
import com.ezylang.evalex.data.util.LazyListWrapper;
import java.util.List;

/** Converter to convert to the ARRAY data type. */
public class ArrayConverter implements ConverterIfc {
  @Override
  public EvaluationValue convert(Object object, ExpressionConfiguration configuration) {
    List<EvaluationValue> list;

    if (object.getClass().isArray()) {
      list = convertArray(object, configuration);
    } else if (object instanceof List) {
      list = new LazyListWrapper((List<?>) object, configuration);
    } else {
      throw illegalArgument(object);
    }

    return EvaluationValue.arrayValue(list);
  }

  @Override
  public boolean canConvert(Object object) {
    return object instanceof List || object.getClass().isArray();
  }

  private List<EvaluationValue> convertArray(Object array, ExpressionConfiguration configuration) {
    if (array instanceof int[]) {
      return new LazyArrayWrapper(
          value -> ((int[]) array)[value], ((int[]) array).length, configuration);
    } else if (array instanceof long[]) {
      return new LazyArrayWrapper(
          value -> ((long[]) array)[value], ((long[]) array).length, configuration);
    } else if (array instanceof double[]) {
      return new LazyArrayWrapper(
          value -> ((double[]) array)[value], ((double[]) array).length, configuration);
    } else if (array instanceof float[]) {
      return new LazyArrayWrapper(
          value -> ((float[]) array)[value], ((float[]) array).length, configuration);
    } else if (array instanceof short[]) {
      return new LazyArrayWrapper(
          value -> ((short[]) array)[value], ((short[]) array).length, configuration);
    } else if (array instanceof char[]) {
      return new LazyArrayWrapper(
          value -> ((char[]) array)[value], ((char[]) array).length, configuration);
    } else if (array instanceof byte[]) {
      return new LazyArrayWrapper(
          value -> ((byte[]) array)[value], ((byte[]) array).length, configuration);
    } else if (array instanceof boolean[]) {
      return new LazyArrayWrapper(
          value -> ((boolean[]) array)[value], ((boolean[]) array).length, configuration);
    } else {
      return new LazyArrayWrapper(
          value -> ((Object[]) array)[value], ((Object[]) array).length, configuration);
    }
  }
}
