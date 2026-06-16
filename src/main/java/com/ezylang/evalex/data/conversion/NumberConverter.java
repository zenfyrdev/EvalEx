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
import com.ezylang.evalex.data.number.NumberUtils;
import com.ezylang.evalex.data.number.NumberValue;
import java.math.BigDecimal;
import java.math.BigInteger;

/** Converter to convert to the NUMBER data type. */
public class NumberConverter implements ConverterIfc {

  @Override
  public EvaluationValue convert(Object object, ExpressionConfiguration configuration) {
    NumberValue number;

    if (object instanceof NumberValue) {
      number = (NumberValue) object;
    } else if (object instanceof BigDecimal) {
      BigDecimal num = (BigDecimal) object;
      if (num.stripTrailingZeros().scale() == 0) number = NumberUtils.of(num.longValue());
      else number = NumberUtils.of(num.doubleValue());
    } else if (object instanceof BigInteger) {
      number = NumberUtils.of(((BigInteger) object).longValue());
    } else if (object instanceof Double) {
      number = NumberUtils.of((Double) object);
    } else if (object instanceof Float) {
      number = NumberUtils.of(((Float) object).doubleValue());
    } else if (object instanceof Integer) {
      number = NumberUtils.of((Integer) object);
    } else if (object instanceof Long) {
      number = NumberUtils.of((Long) object);
    } else if (object instanceof Short) {
      number = NumberUtils.of(((Short) object).longValue());
    } else if (object instanceof Byte) {
      number = NumberUtils.of(((Byte) object).longValue());
    } else {
      throw illegalArgument(object);
    }

    return EvaluationValue.numberValue(number);
  }

  @Override
  public boolean canConvert(Object object) {
    return (object instanceof BigDecimal
        || object instanceof BigInteger
        || object instanceof Double
        || object instanceof Float
        || object instanceof Integer
        || object instanceof Long
        || object instanceof Short
        || object instanceof Byte
        || object instanceof NumberValue);
  }
}
