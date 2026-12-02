package com.shopsmart.entity;

public enum StatutCommande {
    EN_ATTENTE, VALIDEE, EXPEDIEE, LIVREE, ANNULEE;

    public boolean peutPasserA(StatutCommande cible) {
        return switch (this) {
            case EN_ATTENTE -> cible == VALIDEE || cible == ANNULEE;
            case VALIDEE -> cible == EXPEDIEE || cible == ANNULEE;
            case EXPEDIEE -> cible == LIVREE;
            case LIVREE, ANNULEE -> false;
        };
    }
}
