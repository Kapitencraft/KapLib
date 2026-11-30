package net.kapitencraft.kap_lib.core.string_converter;

import net.kapitencraft.kap_lib.core.string_converter.args.LiteralValueOperation;
import net.kapitencraft.kap_lib.core.string_converter.args.Operation;

import java.util.List;

public class AlgebraParser<T extends Number> {
    protected final List<Token> code;
    protected int idx = 0;
    protected final AlgebraOperationsStorage<T> operationsStorage;

    public AlgebraParser(List<Token> code, AlgebraOperationsStorage<T> operationsStorage) {
        this.code = code;
        this.operationsStorage = operationsStorage;
    }

    public Operation<T> parse() {
        return dashAlgebra();
    }

    private Operation<T> dashAlgebra() {
        Operation<T> left = dotAlgebra();

        while (check(Token.TokenType.ADD, Token.TokenType.SUB)) {
            Token token = advance();
            Operation<T> right = dotAlgebra();

            switch (token.type()) {
                case ADD -> left = operationsStorage.add().apply(left, right);
                case SUB -> left = operationsStorage.sub().apply(left, right);
            }
        }
        return left;
    }

    private Operation<T> dotAlgebra() {
        Operation<T> left = powAlgebra();

        while (check(Token.TokenType.MUL, Token.TokenType.DIV, Token.TokenType.MOD)) {
            Token token = advance();
            Operation<T> right = powAlgebra();

            switch (token.type()) {
                case MUL -> left = operationsStorage.mul().apply(left, right);
                case DIV -> left = operationsStorage.div().apply(left, right);
                case MOD -> left = operationsStorage.mod().apply(left, right);
            }
        }
        return left;
    }

    private Operation<T> powAlgebra() {
        Operation<T> left = literal();

        while (check(Token.TokenType.POW)) {
            advance();
            Operation<T> right = literal();
            left = operationsStorage.pow().apply(left, right);
        }
        return left;
    }

    protected Operation<T> literal() {
        if (check(Token.TokenType.LIT)) {
            return new LiteralValueOperation<>(operationsStorage.literalExtractor().apply(advance().name()));
        }
        return operationsStorage.refExtractor().apply(advance().name());
    }

    protected boolean check(Token.TokenType... types) {
        if (isAtEnd()) return false;
        Token.TokenType type = peek().type();
        for (Token.TokenType tokenType : types) {
            if (tokenType == type) {
                return true;
            }
        }
        return false;
    }

    protected boolean isAtEnd() {
        return code.size() <= idx;
    }

    protected Token peek() {
        return code.get(idx);
    }

    protected Token advance() {
        return code.get(idx++);
    }
}
