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
package com.ezylang.evalex.bench;

import com.ezylang.evalex.EvaluationContext;
import com.ezylang.evalex.EvaluationException;
import com.ezylang.evalex.Expression;
import com.ezylang.evalex.config.ConstantCollection;
import com.ezylang.evalex.config.ExpressionConfiguration;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.functions.basic.RandomFunction;
import com.ezylang.evalex.functions.basic.RoundFunction;
import com.ezylang.evalex.functions.basic.SqrtFunction;
import com.ezylang.evalex.functions.basic.SumFunction;
import com.ezylang.evalex.parser.ExpressionParser;
import com.ezylang.evalex.parser.ParseException;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
public class ExpressionBench {

  private final String expression =
      "IF(  (x / y >= 3.0) && (z % w == intArray[3]) || (status == \"ACTIVE\"), MAX(CEILING(ABS(x / y + z) / w), FLOOR(ABS(-x / y + z) / w)) ^ 3 + math.sqrt2(x^2 + z^2), MIN(math.round(x * y), ABS(z - w)) * COS(0) )";

  private ExpressionConfiguration configuration;
  private ExpressionParser parser;
  private Expression inlined;
  private EvaluationContext inlinedContext;

  @Setup(Level.Trial)
  public void setup() throws ParseException {
    ConstantCollection.Builder math = ConstantCollection.builder()
        .addConstant("pi", EvaluationValue.numberValue(Math.PI))
        .addConstant("random", EvaluationValue.binaryValue(new RandomFunction()))
        .addConstant("round", EvaluationValue.binaryValue(new RoundFunction()))
        .addConstant("sqrt2", EvaluationValue.binaryValue(new SqrtFunction()))
        .addConstant("sum", EvaluationValue.binaryValue(new SumFunction()));

    ConstantCollection.Builder consts = ConstantCollection.builder(
            ExpressionConfiguration.StandardConstants)
        .addConstant("math", EvaluationValue.structureValue(math.build()))
        .addConstant("default:thing", Expression.convertDoubleValue(10));

    var configuration =
        ExpressionConfiguration.builder().defaultConstants(consts.build()).build();

    this.parser = new ExpressionParser(configuration);

    this.inlined = parser.parse(this.expression);
    this.inlinedContext = EvaluationContext.builder(configuration, this.inlined)
        .parameter("x", Expression.convertDoubleValue(12))
        .parameter("y", Expression.convertDoubleValue(3))
        .parameter("z", Expression.convertDoubleValue(16))
        .parameter("w", Expression.convertDoubleValue(12))
        .parameter("STATUS", EvaluationValue.stringValue("ACTIVE"))
        .parameter("intArray", Expression.convertValue(new int[] {1, 2, 3, 4}, configuration))
        .build();
  }

  // @BenchmarkMode(Mode.AverageTime)
  // @Benchmark
  public void testInlinedParse(Blackhole blackhole) throws ParseException {
    Expression result = parser.parse(this.expression);
    blackhole.consume(result);
  }

  @BenchmarkMode(Mode.Throughput)
  @OutputTimeUnit(TimeUnit.SECONDS)
  @Benchmark
  public void testInlined(Blackhole blackhole) throws EvaluationException {
    EvaluationValue result = this.inlined.solve(this.inlinedContext);
    blackhole.consume(result);
  }
}
