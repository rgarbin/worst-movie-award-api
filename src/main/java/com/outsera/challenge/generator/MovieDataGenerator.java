package com.outsera.challenge.generator;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MovieDataGenerator {

    private static final Random RANDOM = new Random(42);

    public static void main(String[] args) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("year;title;studios;producers;winner");

        // Cenário controlado: empate no maior intervalo
        lines.add("1900;Old Disaster;Studio A;Producer Alpha;yes");
        lines.add("1999;Old Disaster 2;Studio A;Producer Alpha;yes");
        lines.add("2000;Modern Flop;Studio B;Producer Beta;yes");
        lines.add("2099;Modern Flop 2;Studio B;Producer Beta;yes");

        // Cenário controlado: empate no menor intervalo
        lines.add("2008;Quick One;Studio C;Producer Gamma;yes");
        lines.add("2009;Quick Two;Studio C;Producer Gamma;yes");
        lines.add("2018;Fast One;Studio D;Producer Delta;yes");
        lines.add("2019;Fast Two;Studio D;Producer Delta;yes");

        // Cenário controlado: produtor com 3+ vitórias (múltiplos intervalos)
        lines.add("1985;Triple A;Studio E;Producer Epsilon;yes");
        lines.add("1990;Triple B;Studio E;Producer Epsilon;yes");
        lines.add("2000;Triple C;Studio E;Producer Epsilon;yes");

        // Cenário controlado: nomes compostos
        lines.add("1995;Duo Movie A;Studio F;Producer Zeta and Producer Eta;yes");
        lines.add("2002;Duo Movie B;Studio F;Producer Zeta, Producer Theta and Producer Eta;yes");

        // Cenário controlado: vitória única (não deve entrar no cálculo)
        lines.add("2010;Lonely Win;Studio G;Producer Iota;yes");

        // Cenário controlado: indicado mas não venceu (não deve entrar em nada)
        lines.add("2011;Just Nominated;Studio H;Producer Kappa;no");

        // Volume extra aleatório (opcional, ajuda a "encher" o CSV com ruído realista)
        lines.addAll(generateRandomNoise(30));

        Files.write(Path.of("src/main/resources/movielist.csv"), lines);
        System.out.println("Gerado: " + lines.size() + " linhas.");
    }

    private static List<String> generateRandomNoise(int count) {
        List<String> noise = new ArrayList<>();
        String[] studios = {"Studio X", "Studio Y", "Studio Z", "Studio W"};
        String[] producerNames = {
                "John Smith", "Maria Silva", "Carlos Souza", "Anna White",
                "Peter Brown", "Laura Green", "Tom Black", "Julia Reed"
        };

        for (int i = 0; i < count; i++) {
            int year = 1980 + RANDOM.nextInt(45);
            String title = "Random Movie " + i;
            String studio = studios[RANDOM.nextInt(studios.length)];
            String producer = producerNames[RANDOM.nextInt(producerNames.length)];
            String winner = RANDOM.nextBoolean() ? "yes" : "";

            noise.add(String.join(";", String.valueOf(year), title, studio, producer, winner));
        }

        return noise;
    }
}
