@'
# Prédiction de Désabonnement Client (Churn) & Facteurs Explicatifs

Projet académique (Master Data Science & Systèmes d'Information) — Architecture microservices avec Scoring ML natif en Java (**DJL / ONNX**), IA Générative (**Spring AI**, **LangChain4j**, **Ollama**), recherche vectorielle (**PostgreSQL + pgvector**), et tableau de bord **React**.

## Architecture Globale (Roadmap)

- [x] **Phase 1 — Data Science, Explicabilité & Export ONNX** (Python / Scikit-Learn)
- [ ] **Phase 2 — Infrastructure** (PostgreSQL + pgvector, Ollama)
- [ ] **Phase 3 — Microservices Spring Boot / Spring Cloud** (`discovery-service`, `api-gateway`, `customer-service`, `churn-ml-service`, `ai-advisor-service`)
- [ ] **Phase 4 — Frontend React & Simulation**

## Structure du Dépôt

```text
ChurnCustomersProject/
├── data/
│   ├── WA_Fn-UseC_-Telco-Customer-Churn.csv
│   └── processed/                  # Jeux encodés (26 features) & échantillon simulation
├── docs/
│   └── figures/                    # Graphiques EDA, courbes ROC, matrices de confusion, XAI
├── models/
│   ├── churn_model.onnx            # Modèle champion (StandardScaler + Random Forest)
│   └── feature_metadata.json       # Contrat de features & libellés explicatifs
└── notebooks/
    ├── 01_EDA.ipynb                # Analyse exploratoire
    ├── 02_DATA_PROCESSING.ipynb    # Nettoyage, fusion métier & encodage sans fuite de données
    └── 03_MODEL_TRAINING.ipynb     # Comparaison de modèles, explicabilité locale & export ONNX
