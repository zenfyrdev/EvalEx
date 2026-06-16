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

import static com.ezylang.evalex.data.number.NumberUtils.of;

import java.math.BigDecimal;
import org.jetbrains.annotations.NotNull;

public abstract class NumberValue extends Number implements Comparable<NumberValue> {

  public abstract boolean isLong();

  public NumberValue add(NumberValue other) {
    if (this.isLong() && other.isLong()) return of(this.longValue() + other.longValue());

    return of(this.doubleValue() + other.doubleValue());
  }

  public NumberValue multiply(NumberValue other) {
    if (this.isLong() && other.isLong()) return of(this.longValue() * other.longValue());

    return of(this.doubleValue() * other.doubleValue());
  }

  public NumberValue remainder(NumberValue other) {
    if (this.isLong() && other.isLong()) return of(this.longValue() % other.longValue());

    return of(this.doubleValue() % other.doubleValue());
  }

  public NumberValue subtract(NumberValue other) {
    if (this.isLong() && other.isLong()) return of(this.longValue() - other.longValue());

    return of(this.doubleValue() - other.doubleValue());
  }

  public NumberValue divide(NumberValue other) {
    return of(this.doubleValue() / other.doubleValue());
  }

  public NumberValue pow(NumberValue other) {
    return of(Math.pow(this.doubleValue(), other.doubleValue()));
  }

  public NumberValue min(NumberValue other) {
    if (this.isLong() && other.isLong()) return of(Math.min(this.longValue(), other.longValue()));
    return of(Math.min(this.doubleValue(), other.doubleValue()));
  }

  public NumberValue max(NumberValue other) {
    if (this.isLong() && other.isLong()) return of(Math.max(this.longValue(), other.longValue()));
    return of(Math.max(this.doubleValue(), other.doubleValue()));
  }

  public NumberValue round() {
    if (this.isLong()) return this;
    return of(Math.round(this.doubleValue()));
  }

  public NumberValue floor() {
    if (this.isLong()) return this;
    return of(Math.floor(this.doubleValue()));
  }

  public NumberValue ceil() {
    if (this.isLong()) return this;
    return of(Math.ceil(this.doubleValue()));
  }

  public NumberValue sqrt() {
    return of(Math.sqrt(this.doubleValue()));
  }

  public NumberValue abs() {
    if (this.isLong()) return of(Math.abs(this.longValue()));
    return of(Math.abs(this.doubleValue()));
  }

  public NumberValue plus() {
    return this;
  }

  public NumberValue negate() {
    if (this.isLong()) return of(-this.longValue());
    return of(-this.doubleValue());
  }

  public int signum() {
    if (this.isLong()) return Long.signum(this.longValue());
    return (int) Math.signum(this.doubleValue());
  }

  @Override
  public boolean equals(Object obj) {
    if (!(obj instanceof NumberValue)) return false;
    NumberValue value = (NumberValue) obj;

    if (this.isLong()) return this.longValue() == value.longValue();
    return this.doubleValue() == value.doubleValue();
  }

  @Override
  public int hashCode() {
    if (this.isLong()) return Long.hashCode(this.longValue());
    return Double.hashCode(this.doubleValue());
  }

  @Override
  public int compareTo(@NotNull NumberValue other) {
    if (this.isLong() && other.isLong()) return Long.compare(this.longValue(), other.longValue());

    return Double.compare(this.doubleValue(), other.doubleValue());
  }

  public String toPlainString() {
    if (this.isLong()) return Long.toString(this.longValue());
    return BigDecimal.valueOf(this.doubleValue()).toPlainString();
  }

  @Override
  public String toString() {
    if (this.isLong()) return Long.toString(this.longValue());
    return Double.toString(this.doubleValue());
  }
}
