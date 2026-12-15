package io.github.apace100.apoli.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.PowerTypeRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;

import java.util.concurrent.CompletableFuture;

public record PowerTypeArgumentType() implements SerializableArgument.ContextFree<Identifier> {
    public static final PowerTypeArgumentType INSTANCE = new PowerTypeArgumentType();
    public static final SerializableArgument.Type<PowerTypeArgumentType> TYPE = SerializableArgument.singletonType(INSTANCE);

    @Override
    public Type<? extends ContextFree<Identifier>> type() {
        return TYPE;
    }

    public static ArgumentType<Identifier> power() {
        return INSTANCE.toBrigadier();
    }
    
    public Identifier parse(StringReader reader) throws CommandSyntaxException {
        return Identifier.read(reader);
    }

    public static PowerType<?> getPower(CommandContext<CommandSourceStack> context, String argumentName) {
        return PowerTypeRegistry.get(context.getArgument(argumentName, Identifier.class));
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        return SuggestionContext.suggestResource(PowerTypeRegistry.identifiers(), builder);
    }
}
