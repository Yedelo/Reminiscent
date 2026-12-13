/*? if fabric {*/
package at.yedel.reminiscent.utils;



import at.yedel.reminiscent.config.ReminiscentConfig;
import org.polyfrost.oneconfig.api.toggle.v1.ModToggle;



public class ReminiscentModToggle implements ModToggle {
    @Override
    public boolean isEnabled() {
        return ReminiscentConfig.getInstance().enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        ReminiscentConfig.getInstance().enabled = enabled;
        ReminiscentConfig.HANDLER.save();
    }
}/*?}*/