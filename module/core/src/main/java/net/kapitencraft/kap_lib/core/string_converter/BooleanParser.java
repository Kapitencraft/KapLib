package net.kapitencraft.kap_lib.core.string_converter;

import net.kapitencraft.kap_lib.core.string_converter.args.BoolAndOperation;
import net.kapitencraft.kap_lib.core.string_converter.args.Operation;
import net.kapitencraft.kap_lib.core.string_converter.args.bool.BooleanLiteralOperation;
import net.kapitencraft.kap_lib.core.string_converter.args.bool.BooleanNotOperation;
import net.kapitencraft.kap_lib.core.string_converter.args.bool.BooleanOrOperation;
import net.kapitencraft.kap_lib.core.string_converter.args.bool.BooleanXorOperation;

import java.util.List;

public class BooleanParser<T extends Number> extends AlgebraParser<T> {


    public BooleanParser(List<Token> code, AlgebraOperationsStorage<T> literalConverter) {
        super(code, literalConverter);
    }

    public Operation<Boolean> parseBool() {
        return or();
    }

    private Operation<Boolean> or() {
        Operation<Boolean> left = and();

        while (check(Token.TokenType.XOR, Token.TokenType.OR)) {
            if (advance().type() == Token.TokenType.XOR) {
                left = new BooleanXorOperation(left, and());
            } else {
                left = new BooleanOrOperation(left, and());
            }
        }
        return left;
    }

    private Operation<Boolean> and() {
        Operation<Boolean> left = not();

        while (check(Token.TokenType.AND)) {
            advance();
            left = new BoolAndOperation(left, not());
        }
        return left;
    }

    private Operation<Boolean> not() {
        boolean invert = false;
        while (check(Token.TokenType.NOT)) {
            advance();
            invert = !invert;
        }
        Operation<Boolean> op = compare();
        if (invert) {
            return new BooleanNotOperation(op);
        }
        return op;
    }

    private Operation<Boolean> compare() {
        if (check(Token.TokenType.TRUE, Token.TokenType.FALSE)) {
            return new BooleanLiteralOperation(advance().type() == Token.TokenType.TRUE);
        }

        Operation<T> left = parse();

        Token.TokenType next = advance().type();

        Operation<T> right = parse();

        return operationsStorage.compare().apply(left, next, right);
    }
}
