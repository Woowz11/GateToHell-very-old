package org.woowz.gth.helper;

import org.woowz.gth.Gth;

import java.util.Random;

public class Helper {
    /*Сгенерировать случайное целое число*/
    public static int Random(int min, int max){
        Random rand = new Random();
        return rand.nextInt(max-min+1)+min;
    }

    /*Сгенерировать случайное дробное число*/
    public static float Random(float min, float max){
        Random rand = new Random();
        return rand.nextFloat(max-min+1)+min;
    }

    /*Сгенерировать случайное дробное число от 0 до 1*/
    public static float Random(){
        Random rand = new Random();
        return rand.nextFloat();
    }

    /*Получить случайное число от 0 до length*/
    public static int Random(int length){
        Random rand = new Random();
        return rand.nextInt(length);
    }

    /*Сгенерировать случайное дробное число (double)*/
    public static double Random(double min, double max){
        Random rand = new Random();
        return rand.nextDouble(max-min+1)+min;
    }

    /*Отправить сообщение в консоль*/
    public static void Print(String text){
        Gth.LOGGER.info(text);
    }
}
