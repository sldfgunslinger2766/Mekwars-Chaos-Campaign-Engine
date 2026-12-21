package mekwars.client.gui.baseComponents;

import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import megamek.MegaMek;

/**
 * The resource bundle MekWars passes to MegaMek's dialog base classes. MekWars text is not
 * translated, so a key MegaMek does not know is returned as the text itself: a dialog can be
 * given its literal title ("Select a Player") where MegaMek expects a resource key.
 */
public final class MWResources extends ResourceBundle {
    private static final MWResources INSTANCE = new MWResources();

    private final ResourceBundle megamek;

    private MWResources() {
        ResourceBundle bundle;
        try {
            Locale locale = MegaMek.getMMOptions().getLocale();
            bundle = ResourceBundle.getBundle("megamek.client.messages", locale);
        } catch (MissingResourceException ex) {
            bundle = null;
        }
        megamek = bundle;
    }

    public static MWResources getInstance() {
        return INSTANCE;
    }

    @Override
    protected Object handleGetObject(String key) {
        if ((megamek != null) && megamek.containsKey(key)) {
            return megamek.getObject(key);
        }
        return key;
    }

    @Override
    public Enumeration<String> getKeys() {
        return (megamek != null) ? megamek.getKeys() : Collections.emptyEnumeration();
    }
}
