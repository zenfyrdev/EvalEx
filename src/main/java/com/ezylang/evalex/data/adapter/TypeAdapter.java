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

import com.ezylang.evalex.EvaluationContext;
import com.ezylang.evalex.EvaluationException;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.data.adapter.context.IndexAdapterContext;
import com.ezylang.evalex.data.adapter.context.MethodAdapterContext;
import com.ezylang.evalex.data.adapter.context.PropertyAdapterContext;
import java.util.Arrays;

public interface TypeAdapter<T> {

  default EvaluationValue getProperty(
      PropertyAdapterContext<T> context, EvaluationContext evalContext) throws EvaluationException {
    return EvaluationValue.UNDEFINED;
  }

  default EvaluationValue callFunction(
      MethodAdapterContext<T> context, EvaluationContext evalContext) throws EvaluationException {
    return EvaluationValue.UNDEFINED;
  }

  default EvaluationValue getIndex(IndexAdapterContext<T> context, EvaluationContext evalContext)
      throws EvaluationException {
    return EvaluationValue.UNDEFINED;
  }

  static void validateArgCount(MethodAdapterContext<?> ctx, int expected)
      throws EvaluationException {
    if (ctx.getArgs().length != expected)
      throw new EvaluationException(
          ctx.getToken(),
          ctx.getToken().getValue() + " expects " + expected + " args, got "
              + ctx.getArgs().length);
  }

  static void validateArgCount(MethodAdapterContext<?> ctx, int min, int max)
      throws EvaluationException {
    if (ctx.getArgs().length < min || ctx.getArgs().length > max)
      throw new EvaluationException(
          ctx.getToken(),
          ctx.getToken().getValue() + " expects " + min + "-" + max + " args, got "
              + ctx.getArgs().length);
  }

  static void validateArgCount(MethodAdapterContext<?> ctx, int[] expected)
      throws EvaluationException {
    for (int i : expected) {
      if (ctx.getArgs().length == i) return;
    }
    throw new EvaluationException(
        ctx.getToken(),
        ctx.getToken().getValue() + " expects any of " + Arrays.toString(expected)
            + " number of args, got " + ctx.getArgs().length);
  }
}
