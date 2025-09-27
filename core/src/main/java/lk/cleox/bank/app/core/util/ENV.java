package lk.cleox.bank.app.core.util;

import java.io.InputStream;
import java.util.Properties;

public class ENV {
    private static Properties properties=new Properties();
    static {
        try{
            InputStream stream=ENV.class.getClassLoader().getResourceAsStream("application.properties");
            properties.load(stream);
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
}
