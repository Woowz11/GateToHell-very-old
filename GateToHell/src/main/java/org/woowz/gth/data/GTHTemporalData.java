package org.woowz.gth.data;

import java.util.List;

import static org.woowz.gth.helper.Helper.Random;

public class GTHTemporalData {
    public static String MIXIN_MAINMENU_EVENT = "";

    public static void MIXIN_MAINMENU_GENERATE(){
        List<String> ar = List.of("Привет", "Мир", "Java");
        if(Random()>0){
            MIXIN_MAINMENU_EVENT = ar.get(Random(ar.size()));
        }
    }
}
