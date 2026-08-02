package hm.exmeple;


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class MainClasse {

    sealed interface Forme permits Cercle, Rectangle {}

    record Cercle(double rayon) implements Forme {}

    record Rectangle(double largeur, double hauteur) implements Forme {}

    static double aire(Forme forme) {
        return switch (forme) {
            case Cercle(double rayon) ->
                    Math.PI * rayon * rayon;
            case Rectangle(double largeur, double hauteur)
                    when largeur > 0 && hauteur > 0 ->
                    largeur - hauteur;

            case Rectangle(double largeur, double hauteur) ->
                    throw new IllegalArgumentException(
                            "Dimensions invalides : " + largeur + " x " + hauteur
                    );
        };
    }

    public static void main(String[] args) throws Exception {
        // Collection séquencée : getFirst(), getLast(), reversed()
        List<Forme> formes = new ArrayList<>();
        formes.add(new Cercle(3));
        formes.add(new Rectangle(4, 5));
        formes.add(new Cercle(2));

        System.out.println("Première : " + formes.getFirst());
        System.out.println("Dernière : " + formes.getLast());
        System.out.println("Ordre inversé : " + formes.reversed());

        // Un thread virtuel par tâche
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> resultats = formes.stream()
                    .map(forme -> executor.submit(() ->
                            Thread.currentThread()
                                    + " | aire = "
                                    + aire(forme)))
                    .toList();

            for (Future<String> resultat : resultats) {
                System.out.println(resultat.get());
            }
        }
    }
}