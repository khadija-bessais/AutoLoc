
package tn.esprit.autoloc.io;

import java.util.logging.Logger;

public class AgenceLoggerReporter implements IAgenceReporter {

    private static final Logger logger =
            Logger.getLogger(AgenceLoggerReporter.class.getName());

    @Override
    public void putHeader(String msg) {
        logger.info(msg);
    }

    @Override
    public void putTarif(String msg) {
        logger.info(msg);
    }

    @Override
    public void putEffectif(String msg) {
        logger.info(msg);
    }

    @Override
    public String getString() {
        return "";
    }
}
