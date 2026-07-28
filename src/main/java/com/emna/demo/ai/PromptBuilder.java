package com.emna.demo.ai;

import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {

    public String buildPatternGenerationPrompt(String gridSize) {
        return """
                Génère une grille de couleurs %s pour un jeu de mémoire visuelle.
                Utilise une structure intentionnelle (dégradé, symétrie, ou clusters de couleurs proches) — pas aléatoire.

                Réponds UNIQUEMENT avec du JSON valide, sans aucun texte avant ou après, dans exactement ce format :

                {
                  "grid": [
                    ["#couleur1", "#couleur2"],
                    ["#couleur3", "#couleur4"]
                  ]
                }

                Utilise des codes couleur hexadécimaux valides (format #RRGGBB).
                Adapte le nombre de lignes et colonnes à la taille demandée : %s.
                """.formatted(gridSize, gridSize);
    }

    public String buildScoringPrompt(String targetGridJson, String playerGridJson) {
        return """
                Tu es un juge pour un jeu de mémoire visuelle basé sur les couleurs.

                Voici la grille originale (le pattern à mémoriser) :
                %s

                Voici la tentative du joueur (ce qu'il a recréé de mémoire) :
                %s

                Compare les deux grilles cellule par cellule. Pour chaque cellule, détermine :
                - "exact" si la couleur est identique ou quasi identique
                - "family" si la couleur appartient à la même famille (ex: deux nuances de bleu proches)
                - "wrong" si la couleur est complètement différente

                Calcule un score global de 0 à 100 basé sur ces correspondances.
                Identifie aussi la principale erreur récurrente du joueur (dominant_mistake),
                par exemple "corner_blindspot" si les coins sont souvent faux, ou "center_confusion" si c'est le centre.

                Réponds UNIQUEMENT avec du JSON valide, dans exactement ce format :

                {
                  "score": 85,
                  "cell_results": [
                    ["exact", "family"],
                    ["wrong", "exact"]
                  ],
                  "dominant_mistake": "corner_blindspot",
                  "verdict": "Une phrase courte et personnalisée sur la performance du joueur."
                }
                """.formatted(targetGridJson, playerGridJson);
    }

    public String buildCoachingPrompt(String historySummary) {
        return """
                Tu es un coach IA pour un jeu de mémoire visuelle basé sur les couleurs.

                Voici l'historique récent des rounds d'un joueur :
                %s

                Analyse cette progression et génère un message de coaching personnalisé.

                Réponds UNIQUEMENT avec du JSON valide, dans exactement ce format :

                {
                  "headline": "Titre court et motivant du coaching",
                  "observations": [
                    "Observation 1 sur une tendance détectée",
                    "Observation 2 sur une autre tendance"
                  ],
                  "drills": [
                    "Exercice recommandé 1",
                    "Exercice recommandé 2"
                  ],
                  "encouragement": "Message d'encouragement personnalisé basé sur la progression."
                }
                """.formatted(historySummary);
    }

    public String buildDifficultyPrompt(String historySummary) {
        return """
                Tu es un système d'ajustement de difficulté pour un jeu de mémoire visuelle.

                Voici l'historique récent des rounds d'un joueur :
                %s

                Analyse cette progression et recommande les paramètres du prochain round.
                Les niveaux de difficulté possibles sont : BEGINNER, INTERMEDIATE, ADVANCED, EXPERT.
                Les tailles de grille possibles sont : 3x3, 4x4, 5x5.
                Le temps d'exposition va de 3 à 10 secondes (moins de temps = plus difficile).

                Réponds UNIQUEMENT avec du JSON valide, dans exactement ce format :

                {
                  "difficulty": "INTERMEDIATE",
                  "grid_size": "4x4",
                  "exposure_time": 5,
                  "reasoning": "Courte explication du choix de ces paramètres."
                }
                """.formatted(historySummary);
    }
}