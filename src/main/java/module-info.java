/**
 * Módulo principal do Sistema de Gestão de Vendas
 * Define as dependências e pacotes exportados
 */
module org.cleansoft.sistemastockvenda {
    // Módulos JavaFX necessários
    requires javafx.controls;
    requires javafx.fxml;

    // Módulo MySQL JDBC
    requires java.sql;

    // Abre os pacotes para o JavaFX poder acessar via reflexão
    opens org.cleansoft.sistemastockvenda to javafx.fxml;
    opens org.cleansoft.sistemastockvenda.controller to javafx.fxml;
    opens org.cleansoft.sistemastockvenda.model to javafx.base;

    // Exporta os pacotes principais
    exports org.cleansoft.sistemastockvenda;
    exports org.cleansoft.sistemastockvenda.controller;
    exports org.cleansoft.sistemastockvenda.model;
}

