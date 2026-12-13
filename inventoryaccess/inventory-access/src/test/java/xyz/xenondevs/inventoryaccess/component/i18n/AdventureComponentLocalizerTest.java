package xyz.xenondevs.inventoryaccess.component.i18n;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.translation.GlobalTranslator;
import net.kyori.adventure.translation.Translator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import xyz.xenondevs.inventoryaccess.component.AdventureComponentWrapper;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventureComponentLocalizerTest {
    
    // A plain Translator rather than a TranslationRegistry, which Adventure 5 removed.
    private static final Translator TRANSLATOR = new Translator() {
        
        private final Map<String, String> formats = Map.of(
            "test.greeting/fr", "Bonjour {0}",
            "test.greeting/en", "Hello {0}",
            "test.invui/en", "from Adventure");
        
        @Override
        public @NotNull Key name() {
            return Key.key("invui", "test");
        }
        
        @Override
        public @Nullable MessageFormat translate(@NotNull String key, @NotNull Locale locale) {
            String format = this.formats.get(key + "/" + locale.getLanguage());
            return format == null ? null : new MessageFormat(format, locale);
        }
        
    };
    
    @BeforeAll
    public static void registerTranslations() {
        GlobalTranslator.translator().addSource(TRANSLATOR);
        Languages.getInstance().addLanguage("en_us", Map.of("test.invui", "from InvUI"));
    }
    
    @AfterAll
    public static void unregisterTranslations() {
        GlobalTranslator.translator().removeSource(TRANSLATOR);
        Languages.getInstance().addLanguage("en_us", Map.of());
    }
    
    private static String plain(String lang, Component component) {
        return text(AdventureComponentLocalizer.getInstance().localize(lang, component));
    }
    
    /**
     * The component's text, or its key while it is still translatable.
     */
    private static String text(Component component) {
        StringBuilder builder = new StringBuilder();
        if (component instanceof TextComponent)
            builder.append(((TextComponent) component).content());
        else if (component instanceof TranslatableComponent)
            builder.append('[').append(((TranslatableComponent) component).key()).append(']');
        component.children().forEach(child -> builder.append(text(child)));
        return builder.toString();
    }
    
    @Test
    public void rendersAdventureTranslationsInTheViewersLanguage() {
        Component greeting = Component.translatable("test.greeting", Component.text("Steve"));
        
        assertEquals("Bonjour Steve", plain("fr_fr", greeting));
        assertEquals("Hello Steve", plain("en_us", greeting));
    }
    
    @Test
    public void rendersTranslatableChildren() {
        Component name = Component.text("> ").append(Component.translatable("test.greeting", Component.text("Alex")));
        
        assertEquals("> Hello Alex", plain("en_gb", name));
    }
    
    @Test
    public void prefersInvUIsOwnLanguages() {
        assertEquals("from InvUI", plain("en_us", Component.translatable("test.invui")));
    }
    
    @Test
    public void leavesUnknownKeysToTheClient() {
        Component vanilla = Component.translatable("block.minecraft.stone");
        
        assertEquals(vanilla, AdventureComponentLocalizer.getInstance().localize("fr_fr", vanilla));
    }
    
    @Test
    public void appliesThroughTheWrapper() {
        AdventureComponentWrapper wrapper = new AdventureComponentWrapper(Component.translatable("test.greeting", Component.text("Steve")));
        
        assertEquals(GsonComponentSerializer.gson().serialize(
                AdventureComponentLocalizer.getInstance().localize("fr_ca", Component.translatable("test.greeting", Component.text("Steve")))),
            wrapper.localized("fr_ca").serializeToJson());
        assertEquals("Bonjour Steve", plain("fr_ca", Component.translatable("test.greeting", Component.text("Steve"))));
    }
    
}
