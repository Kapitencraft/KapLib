package net.kapitencraft.kap_lib.core.string_converter.converter;

import com.mojang.serialization.Codec;
import net.kapitencraft.kap_lib.core.string_converter.Token;
import net.kapitencraft.kap_lib.core.string_converter.args.Operation;
import net.kapitencraft.kap_lib.core.string_converter.param_storage.ParamStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public abstract class TextConverter<T> {
    protected static <T extends TextConverter<?>> Codec<T> createCodec(Function<String, T> constructor) {
        return Codec.STRING.xmap(constructor, TextConverter::toLiteral);
    }

    private final Operation<T> operation;
    private final String code;

    protected TextConverter(Operation<T> operation, String code) {
        this.operation = operation;
        this.code = code;
    }

    private String toLiteral() {
        return code;
    }

    @Override
    public String toString() {
        return "Converting: '" + operation + "'";
    }

    public T transfer(ParamStorage storage) {
        return this.operation.value(storage);
    }

    private static final Map<String, Token.TokenType> KEYWORDS = Map.of(
            "and", Token.TokenType.AND,
            "not", Token.TokenType.NOT,
            "or", Token.TokenType.OR,
            "xor", Token.TokenType.XOR,
            "true", Token.TokenType.TRUE,
            "false", Token.TokenType.FALSE
    );

    protected static List<Token> parseTokens(String args) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        while (i < args.length()) {
            switch (args.charAt(i)) {
                case '/' -> tokens.add(new Token("/", Token.TokenType.DIV));
                case '*' -> tokens.add(new Token("*", Token.TokenType.MUL));
                case '+' -> tokens.add(new Token("+", Token.TokenType.ADD));
                case '-' -> tokens.add(new Token("-", Token.TokenType.SUB));
                case '%' -> tokens.add(new Token("%", Token.TokenType.MOD));
                case '^' -> tokens.add(new Token("^", Token.TokenType.POW));
                case '<' -> {
                    if (args.charAt(i + 1) == '=') {
                        tokens.add(new Token("<=", Token.TokenType.LE));
                    } else
                        tokens.add(new Token("<", Token.TokenType.L));
                }
                case '>' -> {
                    if (args.charAt(i + 1) == '=') {
                        tokens.add(new Token(">=", Token.TokenType.GE));
                    } else
                        tokens.add(new Token(">", Token.TokenType.G));
                }
                case '=' -> tokens.add(new Token("=", Token.TokenType.E));
                case '!' -> {
                    if (args.charAt(i + 1) == '=') {
                        tokens.add(new Token("!=", Token.TokenType.UE));
                    }
                }
                case ' ' -> {}
                default -> {
                    int sI = i;
                    if (args.charAt(i) >= '0' && args.charAt(i) <= '9') {
                        do {
                            i++;
                        } while (i < args.length() && Character.isDigit(args.charAt(i)));
                        String text = args.substring(sI, i);
                        tokens.add(new Token(text, KEYWORDS.getOrDefault(text, Token.TokenType.LIT)));
                    } else {
                        do {
                            i++;
                        } while (i < args.length() && Character.isAlphabetic(args.charAt(i)));
                        tokens.add(new Token(args.substring(sI, i), Token.TokenType.REF));
                    }
                }
            }
            i++;
        }
        return tokens;
    }
}