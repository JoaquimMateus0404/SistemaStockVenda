package org.cleansoft.sistemastockvenda.util;

import org.cleansoft.sistemastockvenda.model.Usuario;

/**
 * Classe utilitária para gerenciar a sessão do usuário logado
 * Mantém informações do usuário atual em memória
 *
 * @author Sistema de Gestão de Vendas
 */
public class SessionManager {

    /** Instância única do gerenciador de sessão (Singleton) */
    private static SessionManager instance;

    /** Usuário atualmente logado no sistema */
    private Usuario usuarioLogado;

    /**
     * Construtor privado para implementar Singleton
     */
    private SessionManager() {
    }

    /**
     * Obtém a instância única do SessionManager
     *
     * @return Instância do SessionManager
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Define o usuário logado
     *
     * @param usuario Usuário que fez login
     */
    public void setUsuarioLogado(Usuario usuario) {
        this.usuarioLogado = usuario;
    }

    /**
     * Obtém o usuário logado
     *
     * @return Usuário logado ou null se ninguém estiver logado
     */
    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    /**
     * Verifica se há algum usuário logado
     *
     * @return true se há usuário logado, false caso contrário
     */
    public boolean isLoggedIn() {
        return usuarioLogado != null;
    }

    /**
     * Verifica se o usuário logado é administrador
     *
     * @return true se for administrador, false caso contrário
     */
    public boolean isAdministrador() {
        return isLoggedIn() && usuarioLogado.isAdministrador();
    }

    /**
     * Realiza o logout do sistema
     * Remove o usuário da sessão
     */
    public void logout() {
        this.usuarioLogado = null;
    }

    /**
     * Obtém o nome do usuário logado
     *
     * @return Nome do usuário ou "Não logado"
     */
    public String getNomeUsuarioLogado() {
        return isLoggedIn() ? usuarioLogado.getNome() : "Não logado";
    }
}

