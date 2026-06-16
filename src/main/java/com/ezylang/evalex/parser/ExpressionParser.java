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
package com.ezylang.evalex.parser;

import com.ezylang.evalex.Expression;
import com.ezylang.evalex.config.ExpressionConfiguration;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.data.adapter.ImmutableTypeAdapter;
import com.ezylang.evalex.data.adapter.TypeAdapter;
import com.ezylang.evalex.data.adapter.context.MethodAdapterContext;
import com.ezylang.evalex.data.adapter.context.PropertyAdapterContext;
import com.ezylang.evalex.functions.FunctionIfc;
import com.ezylang.evalex.operators.OperatorIfc;
import com.ezylang.evalex.parser.solvables.*;
import java.util.List;
import lombok.Getter;

@Getter
public class ExpressionParser {
  private final ExpressionConfiguration configuration;
  private final Tokenizer tokenizer;
  private final ShuntingYardConverter converter;

  public ExpressionParser(ExpressionConfiguration configuration) {
    this.configuration = configuration;
    this.tokenizer = new Tokenizer(configuration);
    this.converter = new ShuntingYardConverter(configuration);
  }

  public Expression parse(String expression) throws ParseException {
    var tokens = this.tokenizer.parse(expression);
    var AST = this.converter.toAbstractSyntaxTree(expression, tokens);
    var solvable = this.solve(AST);
    return new Expression(expression, solvable);
  }

  private Solvable solve(ASTNode node) throws ParseException {
    return this.solve0(node);
  }

  private Solvable solve0(ASTNode node) throws ParseException {
    List<ASTNode> astParams = node.getParameters();
    Token token = node.getToken();

    switch (token.getType()) {
      case NUMBER_LITERAL:
        return numberLiteral(token);
      case STRING_LITERAL:
        return stringLiteral(token);
      case VARIABLE_OR_CONSTANT:
        return variableOrConstant(token);
      case PREFIX_OPERATOR:
      case POSTFIX_OPERATOR:
        return operators(token, astParams);
      case INFIX_OPERATOR:
        return infixOperator(token, astParams);
      case ARRAY_INDEX:
        return arrayIndex(token, astParams);
      case STRUCTURE_SEPARATOR:
        return structureSeparator(token, astParams);
      case FUNCTION:
        return function(token, astParams);
    }
    throw new ParseException(token, "Unsolvable token type!");
  }

  private Solvable numberLiteral(Token token) {
    var number = EvaluationValue.numberOfString(token.getValue());
    return new ConstantSolvable(number);
  }

  private Solvable stringLiteral(Token token) {
    var literal = EvaluationValue.stringValue(token.getValue());
    return new ConstantSolvable(literal);
  }

  private Solvable variableOrConstant(Token token) {
    var constants = configuration.getDefaultConstants();

    if (constants.containsKey(token.getValue())) {
      return new ConstantSolvable(constants.get(token.getValue()));
    }

    return new VariableSolvable(token);
  }

  private Solvable operators(Token token, List<ASTNode> astParams) throws ParseException {
    Solvable[] params = this.solve(astParams);
    OperatorIfc op = token.getOperatorDefinition();
    return (context, depth) -> op.evaluate(context, token, params[0].solve(context, depth + 1));
  }

  private Solvable infixOperator(Token token, List<ASTNode> astParams) throws ParseException {
    Solvable[] params = this.solve(astParams);
    OperatorIfc op = token.getOperatorDefinition();

    if (op.isOperandLazy()) {
      return (context, depth) -> {
        EvaluationValue left = Expression.convertValue(params[0], context);
        EvaluationValue right = Expression.convertValue(params[1], context);
        return op.evaluate(context, token, left, right);
      };
    } else {
      return (context, depth) -> {
        EvaluationValue left = params[0].solve(context, depth + 1);
        EvaluationValue right = params[1].solve(context, depth + 1);
        return op.evaluate(context, token, left, right);
      };
    }
  }

  private Solvable arrayIndex(Token token, List<ASTNode> astParams) throws ParseException {
    Solvable[] params = this.solve(astParams);
    return new ArraySolvable(params, token);
  }

  private Solvable structureSeparator(Token token, List<ASTNode> astParams) throws ParseException {
    Solvable[] params = this.solve(astParams);
    ASTNode nameNode = astParams.get(1);
    Token nameToken = nameNode.getToken();

    if (params[0] instanceof ConstantSolvable) {
      Solvable maybe = this.tryConstant((ConstantSolvable) params[0], nameNode, nameToken);
      if (maybe != null) return maybe;
    }

    if (nameToken.getType() == Token.TokenType.FUNCTION) {
      Solvable[] funcParams = this.solve(nameNode.getParameters());
      return new StructureSolvable(params, token, nameToken, funcParams);
    } else {
      return new StructureSolvable(params, token, nameToken, null);
    }
  }

  private Solvable tryConstant(ConstantSolvable cs, ASTNode nameNode, Token nameToken)
      throws ParseException {
    if (cs.getConstantValue().isNullValue()) return null;

    var _obj = cs.getConstantValue().getValue();
    TypeAdapter<Object> adapter =
        (TypeAdapter<Object>) this.configuration.getTypeAdapterRegistry().find(_obj.getClass());
    if (!(adapter instanceof ImmutableTypeAdapter)) return null;
    ImmutableTypeAdapter<Object> mapAdapter = ((ImmutableTypeAdapter<Object>) adapter);

    if (nameToken.getType() == Token.TokenType.FUNCTION) {
      Solvable[] funcParams = this.solve(nameNode.getParameters());
      return mapAdapter.resolveConstantFunction(new MethodAdapterContext<>(
          _obj, nameToken.getValue(), nameToken, funcParams, this.configuration));
    } else {
      return mapAdapter.resolveConstantProperty(
          new PropertyAdapterContext<>(_obj, nameToken.getValue(), nameToken, this.configuration));
    }
  }

  private Solvable function(Token token, List<ASTNode> astParams) throws ParseException {
    FunctionIfc fn = token.getFunctionDefinition();
    // structure functions are still FUNCTION tokens, but they don't have a definition.
    // this is safe bc those tokens are never actually evaluated.
    if (token.getFunctionDefinition() == null) return Solvable.UNDEFINED;
    Solvable[] params = this.solve(astParams);
    return new FunctionSolvable(fn, params, token);
  }

  private Solvable[] solve(List<ASTNode> astParams) throws ParseException {
    Solvable[] params = new Solvable[astParams.size()];
    for (int i = 0; i < astParams.size(); i++) {
      params[i] = this.solve(astParams.get(i));
    }
    return params;
  }
}
