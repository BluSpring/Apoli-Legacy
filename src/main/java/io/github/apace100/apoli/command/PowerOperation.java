package io.github.apace100.apoli.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.apace100.apoli.power.CooldownPower;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.VariableIntPower;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.ScoreAccess;

import java.util.concurrent.CompletableFuture;

// Very similar to OperationArgumentType, but modified to make it work with resources.
public record PowerOperation() implements SerializableArgument.ContextFree<PowerOperation.Operation> {
    public static final PowerOperation INSTANCE = new PowerOperation();
    public static final SerializableArgument.Type<PowerOperation> TYPE = SerializableArgument.singletonType(INSTANCE);

    public static final SimpleCommandExceptionType INVALID_OPERATION = new SimpleCommandExceptionType(Component.translatable("arguments.operation.invalid"));
    public static final SimpleCommandExceptionType DIVISION_ZERO_EXCEPTION = new SimpleCommandExceptionType(Component.translatable("arguments.operation.div0"));

    public static ArgumentType<PowerOperation.Operation> operation() {
        return INSTANCE.toBrigadier();
    }

    @Override
    public Type<? extends ContextFree<Operation>> type() {
        return TYPE;
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        return SuggestionContext.suggest(new String[]{"=", "+=", "-=", "*=", "/=", "%=", "<", ">", "><"}, builder);
    }

    @Override
    public PowerOperation.Operation parse(StringReader stringReader) throws CommandSyntaxException {
        if (!stringReader.canRead()) throw INVALID_OPERATION.create();

        int i = stringReader.getCursor();
        while(stringReader.canRead() && stringReader.peek() != ' ') stringReader.skip();

        String stringOperator = stringReader.getString().substring(i, stringReader.getCursor());
        switch (stringOperator) {
            case "=":
                return (power, score) -> {
                    if(power instanceof VariableIntPower) {
                        ((VariableIntPower)power).setValue(score.get());
                    } else if(power instanceof CooldownPower) {
                        ((CooldownPower)power).setCooldown(score.get());
                    }
                };
            case "+=":
                return (power, score) -> {
                    if(power instanceof VariableIntPower) {
                        ((VariableIntPower) power).setValue(((VariableIntPower) power).getValue() + score.get());
                    } else if(power instanceof CooldownPower) {
                        ((CooldownPower)power).modify(score.get());
                    }
                };
            case "-=":
                return (power, score) -> {
                    if(power instanceof VariableIntPower) {
                        ((VariableIntPower) power).setValue(((VariableIntPower) power).getValue() - score.get());
                    } else if(power instanceof CooldownPower) {
                        ((CooldownPower)power).modify(-score.get());
                    }
                };
            case "*=":
                return (power, score) -> {
                    if(power instanceof VariableIntPower) {
                        ((VariableIntPower) power).setValue(((VariableIntPower) power).getValue() * score.get());
                    } else if(power instanceof CooldownPower) {
                        ((CooldownPower)power).setCooldown(((CooldownPower)power).getRemainingTicks() * score.get());
                    }
                };
            case "/=":
                return (power, score) -> {
                    if(power instanceof VariableIntPower) {
                        VariableIntPower resource = (VariableIntPower)power;
                        int r = resource.getValue();
                        int s = score.get();
                        if (s == 0) {
                            throw DIVISION_ZERO_EXCEPTION.create();
                        } else {
                            resource.setValue(Math.floorDiv(r, s));
                        }
                    } else if(power instanceof CooldownPower) {
                        CooldownPower cooldownPower = (CooldownPower)power;
                        int c = cooldownPower.getRemainingTicks();
                        int s = score.get();
                        if (s == 0) {
                            throw DIVISION_ZERO_EXCEPTION.create();
                        } else {
                            cooldownPower.setCooldown(Math.floorDiv(c, s));
                        }
                    }
                };
            case "%=":
                return (power, score) -> {
                    if(power instanceof VariableIntPower) {
                        VariableIntPower resource = (VariableIntPower) power;
                        int r = resource.getValue();
                        int s = score.get();
                        if (s == 0) {
                            throw DIVISION_ZERO_EXCEPTION.create();
                        } else {
                            resource.setValue(Math.floorMod(r, s));
                        }
                    } else if(power instanceof CooldownPower) {
                        CooldownPower cooldownPower = (CooldownPower)power;
                        int c = cooldownPower.getRemainingTicks();
                        int s = score.get();
                        if (s == 0) {
                            throw DIVISION_ZERO_EXCEPTION.create();
                        } else {
                            cooldownPower.setCooldown(Math.floorMod(c, s));
                        }
                    }
                };
            case "<":
                return (power, score) -> {
                    if(power instanceof VariableIntPower) {
                        VariableIntPower resource = (VariableIntPower) power;
                        resource.setValue(Math.min(resource.getValue(), score.get()));
                    } else if(power instanceof CooldownPower) {
                        CooldownPower cooldownPower = (CooldownPower)power;
                        cooldownPower.setCooldown(Math.min(cooldownPower.getRemainingTicks(), score.get()));
                    }
                };
            case ">":
                return (power, score) -> {
                    if(power instanceof VariableIntPower) {
                        VariableIntPower resource = (VariableIntPower) power;
                        resource.setValue(Math.max(resource.getValue(), score.get()));
                    } else if(power instanceof CooldownPower) {
                        CooldownPower cooldownPower = (CooldownPower)power;
                        cooldownPower.setCooldown(Math.max(cooldownPower.getRemainingTicks(), score.get()));
                    }
                };
            case "><":
                return (power, score) -> {
                    if(power instanceof VariableIntPower) {
                        VariableIntPower resource = (VariableIntPower) power;
                        int v = score.get();
                        score.set(resource.getValue());
                        resource.setValue(v);
                    } else if(power instanceof CooldownPower) {
                        CooldownPower cooldownPower = (CooldownPower)power;
                        int v = score.get();
                        score.set(cooldownPower.getRemainingTicks());
                        cooldownPower.setCooldown(v);
                    }
                };
            default:
                throw INVALID_OPERATION.create();
        }
    }

    public interface Operation {
        void apply(Power power, ScoreAccess score) throws CommandSyntaxException;
    }
}
