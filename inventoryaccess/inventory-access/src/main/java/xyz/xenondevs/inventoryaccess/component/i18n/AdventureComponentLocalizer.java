package xyz.xenondevs.inventoryaccess.component.i18n;

import net.kyori.adventure.text.*;
import net.kyori.adventure.translation.GlobalTranslator;
import net.kyori.adventure.translation.Translator;
import xyz.xenondevs.inventoryaccess.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AdventureComponentLocalizer extends ComponentLocalizer<Component> {
    
    private static final AdventureComponentLocalizer INSTANCE = new AdventureComponentLocalizer();
    
    // args() was removed in Adventure 5 (Paper 26.2+), its replacement arguments() does not exist before Adventure 4.15
    private static final Method ARGUMENTS_METHOD = findArgumentsMethod();
    
    private AdventureComponentLocalizer() {
        super(Component::text);
    }
    
    public static AdventureComponentLocalizer getInstance() {
        return INSTANCE;
    }
    
    private static Method findArgumentsMethod() {
        Method method = ReflectionUtils.getMethodOrNull(TranslatableComponent.class, false, "args");
        return method != null ? method : ReflectionUtils.getMethod(TranslatableComponent.class, false, "arguments");
    }
    
    private static List<Component> getArguments(TranslatableComponent component) {
        List<? extends ComponentLike> arguments = ReflectionUtils.invokeMethod(ARGUMENTS_METHOD, component);
        return arguments.stream().map(ComponentLike::asComponent).collect(Collectors.toList());
    }
    
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public Component localize(String lang, Component component) {
        if (!(component instanceof BuildableComponent))
            throw new IllegalStateException("Component is not a BuildableComponent");
        
        return localize(lang, (BuildableComponent) component);
    }
    
    @SuppressWarnings("NonExtendableApiUsage")
    private <C extends BuildableComponent<C, B>, B extends ComponentBuilder<C, B>> BuildableComponent<?, ?> localize(String lang, BuildableComponent<C, B> component) {
        ComponentBuilder<?, ?> builder;
        if (component instanceof TranslatableComponent) {
            builder = localizeTranslatable(lang, (TranslatableComponent) component).toBuilder();
        } else {
            builder = component.toBuilder();
        }
        
        builder.mapChildrenDeep(child -> {
            if (child instanceof TranslatableComponent)
                return localizeTranslatable(lang, (TranslatableComponent) child);
            return child;
        });
        
        return builder.build();
    }
    
    private BuildableComponent<?, ?> localizeTranslatable(String lang, TranslatableComponent component) {
        var formatString = Languages.getInstance().getFormatString(lang, component.key());
        if (formatString == null)
            return renderGlobally(lang, component);
        
        var children = decomposeFormatString(lang, formatString, component, getArguments(component));
        return Component.textOfChildren(children.toArray(ComponentLike[]::new)).style(component.style());
    }
    
    /**
     * Renders a translatable component that InvUI's own {@link Languages} do not know through Adventure's
     * {@link GlobalTranslator}, so that translations registered with Adventure (by any plugin) also apply to
     * item names, lore and window titles, which the server does not translate on its own.
     * A key no translator knows is left for the client to translate.
     */
    private static BuildableComponent<?, ?> renderGlobally(String lang, TranslatableComponent component) {
        Locale locale = Translator.parseLocale(lang);
        if (locale == null)
            return component;
        
        Component rendered = GlobalTranslator.render(component, locale);
        return rendered instanceof BuildableComponent ? (BuildableComponent<?, ?>) rendered : component;
    }
    
}
