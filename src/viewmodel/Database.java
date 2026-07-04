/**
 * Classe para salvar informações no Banco de dados Postgree.
 *
 * @author Pablo F. L.
 * @version 1.0.0.12
 * @since 2025
 * Última modificação: 14/09/2025 - Ajuste para padrão de projetos MVVM
*/

package src.viewmodel;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Enumeration;


//psql -U postgres -d postgres      ou      psql -U pablo -d postgres
//senha: 3638

/*
 * \l	Lista todos os bancos de dados
 * \c   nome_do_banco	Conecta a um banco específico
 * \dt	Lista todas as tabelas do banco atual
 * \d   nome_da_tabela	Mostra a estrutura da tabela
 * \q	Sai do terminal psql
 * 
 * 
 * TRUNCATE TABLE partidas RESTART IDENTITY;    Deleta todas as tuplas e reinicia o contador de ID
 * SELECT SUM(lucro) FROM partidas;             Calcula o lucro total das jogadas
 * 
 */
public class Database{
    private Connection conn;
    private Statement stm;
    private String url;
    private String sql;

    /*
     * É preciso configurar o postgree antes criando um banco de dados com nome 'blackjackslotdb'
     */

    public Database() throws SQLException{    
        url = "jdbc:postgresql://localhost:5432/blackjackslotdb";
        conn = DriverManager.getConnection(url, "seu_usuario_aqui", "sua_senha_aqui");
        stm = conn.createStatement();

        //criando a tabela
        sql = "CREATE TABLE IF NOT EXISTS partidas (" +
            "id SERIAL PRIMARY KEY, " +
            "status VARCHAR(10), " +
            "valor NUMERIC(10,2) NOT NULL, " +
            "lucro NUMERIC(10,2) NOT NULL, " +
            "placar_player1 INTEGER NOT NULL, " +
            "placar_player2 INTEGER NOT NULL, " +
            "vencedor VARCHAR(10), " +
            "data_hora TIMESTAMP NOT NULL DEFAULT NOW())";

        stm.executeUpdate(sql);
        conn.setAutoCommit(true);

    }

    /**
     * Método que insere valores na tabela {@code partidas} do Banco de dados {@code blackjackSlotDB}
     * 
     * @param status Status da partida atual {@code Finalizada} | {@code Empate} | {@code Estouro}.
     * @param valor Valor em aposta na partida (considerando décimos).
     * @param lucro Lucro do dev na partida.
     * @param placar_p1 Placar do jogador 1.
     * @param placar_p2 Placar do jogador 2.
     * @param vencedor Vencedor da partida.
     * @throws SQLException
     */
    public void insertIntoTable(String status, BigDecimal valor, BigDecimal lucro, int placar_p1, int placar_p2, String vencedor) throws SQLException{
        String sql = "INSERT INTO partidas(status, valor, lucro, placar_player1, placar_player2, vencedor) VALUES (?,?,?,?,?,?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, status);
        ps.setBigDecimal(2, valor);
        ps.setBigDecimal(3, lucro);
        ps.setInt(4, placar_p1);
        ps.setInt(5, placar_p2);
        ps.setString(6, vencedor);
        ps.executeUpdate();
        //conn.commit(); //commit necessário se nao estiver usando conn.setAutoCommit(false)
        System.out.println("[SISTEMA]: Valor inserido com sucesso no banco de dados.");
    }

}
