/**
 * Conecta a View ao Model, e define a lógica de background das classes na aplicação.
 * "A View conhece a ViewModel, mas a ViewModel não conhece a View."
 *
 * @author Pablo F. L.
 * @version 1.0.0.12
 * @since 2025
 * Última modificação: 10/09/2025 - Ajuste para padrão de projetos MVVM
 */

package src.viewmodel;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import src.model.Cartas;
import src.view.Reel;
import src.view.Sounds;

public class ViewModel {
    private Cartas cartas;   // Model -> Cartas.java
    private Reel reel;
    private Database BlackJackSlotDB; //banco de dados da aplicação
    
    // para binding em Alavanca.java
    private final SimpleBooleanProperty alavancaStatus = new SimpleBooleanProperty(true);
    private final SimpleIntegerProperty placarP1 = new SimpleIntegerProperty(0);
    private final SimpleIntegerProperty placarP2 = new SimpleIntegerProperty(0);
    private int resultadoSoma; //atributo que armazena o valor da soma das 3 cartas sorteadas e dispostas nos 3 rolos.
    
    // para binding em Aposta.java
    private final ObjectProperty<EventHandler<ActionEvent>> actionButtonOK = new SimpleObjectProperty<>();
    private final ObjectProperty<EventHandler<ActionEvent>> actionButtonBACK = new SimpleObjectProperty<>();
    private final SimpleBooleanProperty enableRound = new SimpleBooleanProperty(false);

    private final double PERCENTUAL_GANHOS = 0.05; //PERCENTUAL A SER PAGO AO DESENVOLVEDOR EM CADA APOSTA.
    private int apostaRealizada; //aposta feita por cada jogador
    private int premioEstimado; //prêmio total em disputa (com percentual do dev subtraído) - em formato inteiro pois a interface desconsidera décimos, porém, a aplicação efetua o pagamento considerando décimos.
    private BigDecimal valorPremio, lucroPremio; //valor total (+décimos) a ser pago ao vencedor. Lucro do dev.

    private Runnable showWonPlayer; //verifica quem venceu e chama as animações referentes
    private boolean busted_or_draw; // Para a verificação de empate/estouro
    private final SimpleIntegerProperty codeVictory = new SimpleIntegerProperty(-1);
    private final SimpleBooleanProperty anotherRound = new SimpleBooleanProperty(false);
    private boolean matchInProgress = false; // identifica uma partida em andamento.
    private String status; //status da partida

    public static final String RESET = "\u001B[0m";
    public static final String GREEN = "\u001B[92m";   // Verde brilhante
    public static final String RED = "\u001B[91m";  
    public static final String YELLOW = "\u001B[93m";

    public ViewModel(){
        
        cartas = new Cartas(); // Instancia da classe que irá gerenciar as cartas do jogo.

        try{
            BlackJackSlotDB = new Database(); //banco de dados pra salvar informações sobre vencedores, quantias, horario, etc.
            System.out.println("[SISTEMA]: Banco PostgreeSQL iniciado com sucesso!");
        } catch(SQLException e){
            System.out.println("[SISTEMA]: ERRO em Database.java - "+e.getMessage());
        }

        /*
         * Verificação de vencedor
         * 
         * 
        */
        showWonPlayer = () -> { //definindo ação
            Sounds.play("win");
            if (placarP1.get() > 21 && placarP2.get() > 21) {
                codeVictory.set(3);
                setStatus("ESTOURO");
                System.out.println(RED+"[SISTEMA]: Ambos perderam pois tiveram cartas maiores que 21. Uma nova partida será habilitada."+RESET); 
                anotherRound.set(true); // habilita um novo round.
                busted_or_draw = false; //false = estouro. importante para a etapa de verificação de empate/estouro
            } else if (placarP1.get() > 21) {
                codeVictory.set(1);
                setStatus("FINALIZADA");
                System.out.println(GREEN+"[SISTEMA]: Player 2 venceu a rodada e ganhou R$ "+premioEstimado+"."+RESET);
            } else if (placarP2.get() > 21) {
                codeVictory.set(0);
                setStatus("FINALIZADA");
                System.out.println(GREEN+"[SISTEMA]: Player 1 venceu a rodada e ganhou R$ "+premioEstimado+"."+RESET);
            } else if (placarP1.get() > placarP2.get()) {
                codeVictory.set(0);
                setStatus("FINALIZADA");
                System.out.println(GREEN+"[SISTEMA]: Player 1 venceu a rodada e ganhou R$ "+premioEstimado+"."+RESET);
            } else if (placarP2.get() > placarP1.get()) {
                codeVictory.set(1);
                setStatus("FINALIZADA");
                System.out.println(GREEN+"[SISTEMA]: Player 2 venceu a rodada e ganhou R$ "+premioEstimado+"."+RESET);
            } else {
                codeVictory.set(2);
                setStatus("EMPATE");
                System.out.println(YELLOW+"[SISTEMA]: Ocorreu empate! Uma nova partida será habilitada."+RESET);
                anotherRound.set(true); // habilita um novo round.
                busted_or_draw = true; //true = empate. importante para a etapa de verificação de empate/estouro
            }
        };

        /*
         * Configuração de ação do buttonOK e buttonBACK de Aposta.java
         * 
         * 
        */
        actionButtonOK.set(event -> { //usuario pressionou buttonOK
            processandoAposta(); // processa os valores $ inseridos pelo usuario.
            enableRound.set(true); // habilita um novo round
            System.out.println("[SISTEMA]: Nova partida iniciada.");
        });

    }


    /**
     * Sorteia e calcula o resultado da jogada. Define os resultados no placar.
     *
     * @param 
    */
    public void verificaResultadoJogada() {
        cartas.gerarCartas(); //sorteia as cartas que serão mostradas na interface.
        resultadoSoma = cartas.resultadoSoma(); //calcula o resultado da soma até 21
        if(isAlavancaStatus()){ // envia resultado pra inserir no placar.
            placarP1.set(resultadoSoma);
        }else{
            placarP2.set(resultadoSoma);
        }
    } 



    /**
     * Processa a aposta em andamento, calculando o valor total apostado e o prêmio estimado.
     *
     * @param 
    */
    public void processandoAposta(){
        System.out.println("\n[SISTEMA]: Aposta de R$ " + apostaRealizada + " feita para essa rodada.");
        double aux = (apostaRealizada * 2) * (1.0 - PERCENTUAL_GANHOS); //valor do prêmio a ser pago ao vencedor (com décimos)
        valorPremio = new BigDecimal(aux).setScale(2, RoundingMode.HALF_UP);
        double aux2 = (apostaRealizada * 2) * PERCENTUAL_GANHOS; //valor de lucro ao dev.
        lucroPremio = new BigDecimal(aux2).setScale(2, RoundingMode.HALF_UP);
        premioEstimado = valorPremio.intValue(); // valor inteiro do prêmio a ser mostrado na interface (interface nao dá suporte a décimos nessa rev.)
        System.out.println("[SISTEMA]: Prêmio estimado de R$ " + valorPremio + " já com o percentual de "+( PERCENTUAL_GANHOS * 100) +"% subtraído.");
        /*
         * Trecho para gerar QR Code PIX....
         * 
         * 
        */
        
    } 


    /**
     * Referência ao atributo alavancaStatus. Usado para binding
     *
     * @param 
    */
    public BooleanProperty alavancaStatusProperty() { return alavancaStatus; }

    /**
     * Getter do atributo alavancaStatus
     *
     * @param 
    */
    public boolean isAlavancaStatus() { return alavancaStatus.get(); }

    /**
     * Setter do atributo alavancaStatus
     *
     * @param 
    */
    public void setAlavancaStatus(boolean status) { alavancaStatus.set(status); }


     /**
     * Referência ao atributo anotherRound. Usado para binding
     *
     * @param 
    */
    public BooleanProperty anotherRoundProperty() { return anotherRound; }

    /**
     * Getter do atributo anotherRound
     *
     * @param 
    */
    public boolean isAnotherRound() { return anotherRound.get(); }

    /**
     * Setter do atributo anotherRound
     *
     * @param 
    */
    public void setAnotherRound(boolean status) { anotherRound.set(status); }


    /**
     * Referência ao atributo placarP1. Usado para binding
     *
     * @param 
    */
    public IntegerProperty placarP1Property() { return placarP1; }

    /**
     * Getter do atributo placarP1
     *
     * @param 
    */
    public int isPlacarP1() { return placarP1.get(); }

    /**
     * Setter do atributo placarP1
     *
     * @param 
    */
    public void setPlacarP1(int val) { placarP1.set(val); }






    /**
     * Referência ao atributo placarP2. Usado para binding.
     *
     * @param 
    */
    public IntegerProperty placarP2Property() { return placarP2; }

    /**
     * Getter do atributo placarP2
     *
     * @param 
    */
    public int isPlacarP2() { return placarP2.get(); }

    /**
     * Setter do atributo placarP2
     *
     * @param 
    */
    public void setPlacarP2(int val) { placarP2.set(val); }




    /**
     * Getter do ButtonOK. Usado para binding.
     *
     * @param 
    */
    public ObjectProperty<EventHandler<ActionEvent>> actionButtonOKProperty() { return actionButtonOK; }

    /**
     * Getter do ButtonBACK. Usado para binding.
     *
     * @param 
    */
    public ObjectProperty<EventHandler<ActionEvent>> actionButtonBACKProperty() { return actionButtonBACK; }

    /**
     * Getter do enableRound.
     *
     * @param 
    */
    public BooleanProperty isEnableRound() {return enableRound;}


    /**
     * Getter do atributo apostaRealizada.
     *
     * @param 
    */
    public int getApostaRealizada() { return apostaRealizada; }

    /**
     * Setter do atributo apostaRealizada.
     *
     * @param 
    */
    public void setApostaRealizada(int val) { apostaRealizada = val; }


    /**
     * Getter do premio estimado da partida sem os décimos. 
     *
     * @param 
    */
    public int getPremioEstimado() { return premioEstimado; }

    /**
     * Setter do atributo premioEstimado.
     *
     * @param 
    */
    public void setPremioEstimado(int val) { premioEstimado = val; }


        /**
     * Referência ao atributo codeVictory. Usado para binding
     *
     * @param 
    */
    public IntegerProperty codeVictoryProperty() { return codeVictory; }

    /**
     * Getter do atributo codeVictory
     *
     * @param 
    */
    public int isCodeVictory() { return codeVictory.get(); }

    /**
     * Setter do atributo codeVictory
     *
     * @param 
    */
    public void setCodeVictory(int val) { codeVictory.set(val); }


    /**
     * Método de configuração dos digitos do letreiro.
     *
     * @param qtdLetreiros quantidade de letreiros a serem mostrados. Normalmente é configurado em 7 por padrão.
    */
    public int[] configDigitosSplitFlap(int qtdLetreiros){
        int digitos[] = new int[qtdLetreiros];
        int divisor = (int) Math.pow(10, qtdLetreiros-1); // para um letreiro de 7 digitos, é preciso de 6 digitos para o divisor que seria 100000.
        boolean bool = true;
        int digito;
        int premio = premioEstimado;
        //lógica pra extrair os digitos:
        for(int i = 0; i < qtdLetreiros; i++){
            digito = (int) Math.floor(premio / divisor);
            if(digito > 0){
                if(bool){ // só executa a primeira vez que entrar nesse if().
                    digitos[i-1] = 10; //indice 10 refere-se a imagem Split-Flap do "$"
                    bool = false;
                }
                digitos[i] = digito; //salva o digito a ser impresso no placar de apostas.
                premio = premio % divisor; //tira o digito mais significativo do valor apostado. 
            }else{
                if(!bool){
                    digitos[i] = digito; // digitos 0's
                }else{
                    digitos[i] = 11; // indice 11 refere-se a imagem Split-Flap do "."
                }
            }

            divisor = divisor / 10; //reduz uma casa decimal do divisor. para um divisor = 100000, teriamos divisor / 10 = 10000.
        }

        return digitos;
    }


    /**
     * Getter da instância de Cartas na ViewModel.
     *
     * @param
    */
    public Cartas getCartas() { return cartas; }

    /**
     * Getter da instância de Reel na ViewModel.
     *
     * @param
    */
    public Reel getReel() { return reel; }

    /**
     * Getter do atributo que contém o valor somado das 3 cartas sorteadas nos rolos.
     *
     * @param
    */
    public int getResultadoSoma() { return resultadoSoma; }

    /**
     * Getter do atributo que controla o banner de Empate e Estouro.
     *
     * @param
    */
    public boolean getBusted_Or_Draw() { return busted_or_draw; }

    /**
     * Getter do Runnable responsável por identificar o ganhador e habilitar as notificações de Empate ou Estouro.
     *
     * @param
    */
    public Runnable getShowWonPlayer(){ return showWonPlayer; }

    /**
     * Getter do atributo que identifica a partida em andamento.
     *
     * @param
    */
    public boolean isMatchInProgress() { return matchInProgress; }

    /**
     * Setter do atributo que identifica a partida em andamento.
     *
     * @param
    */
    public void setMatchInProgress(boolean matchInProgress) { this.matchInProgress = matchInProgress; }

    /**
     * Getter do valor integral do prêmio com os décimos.
     *
     * @param
    */
    public BigDecimal getValorPremio() { return valorPremio; }


    /**
     * Getter do lucro obtido pelo dev na partida.
     *
     * @param
    */
    public BigDecimal getLucroPremio() { return lucroPremio; }

    /**
     * Getter do Banco de dados da aplicação.
     *
     * @param
    */
    public Database getBlackJackSlotDB() { return BlackJackSlotDB; }

    /**
     * Getter do atributo {@code status}. Armazena o estado final da partida: {@code Finalizada}; {@code Empate}; {@code Estouro}
     *
     * @param
    */
    public String getStatus() { return status; }

    /**
     * Setter do atributo {@code status}.
     * 
     * @param status {@link String} do status.
    */
    public void setStatus(String status) { this.status = status; }

    
    
}
