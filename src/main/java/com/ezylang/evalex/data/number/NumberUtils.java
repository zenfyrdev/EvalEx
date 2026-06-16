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
package com.ezylang.evalex.data.number;

public class NumberUtils {

  public static final NumberValue ZERO = new LongValue(0);

  public static final NumberValue ONE = new LongValue(1);

  public static final NumberValue TEN = new LongValue(10);

  public static final NumberValue MINUS_ONE = new LongValue(-1);

  private static final NumberValue[] ZERO_THROUGH_TEN = new NumberValue[] {
    ZERO,
    ONE,
    new LongValue(2),
    new LongValue(3),
    new LongValue(4),
    new LongValue(5),
    new LongValue(6),
    new LongValue(7),
    new LongValue(8),
    new LongValue(9),
    TEN
  };

  public static NumberValue of(double v) {
    return new DoubleValue(v);
  }

  public static NumberValue of(long v) {
    if (v >= 0 && v <= 10) return ZERO_THROUGH_TEN[(int) v];
    return new LongValue(v);
  }

  public static NumberValue fromString(String str) {
    if (str.regionMatches(true, 0, "0x", 0, 2)) {
      return new LongValue(Long.parseUnsignedLong(str.substring(2), 16));
    }

    for (int i = 0; i < str.length(); i++) {
      char c = str.charAt(i);
      if (c == '.' || c == 'e' || c == 'E') {
        return new DoubleValue(Double.parseDouble(str));
      }
    }

    try {
      return new LongValue(Long.parseLong(str));
    } catch (NumberFormatException e) {
      return new DoubleValue(Double.parseDouble(str));
    }
  }
}
