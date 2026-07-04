/**
 * Incorpora elementos gráficos e os apresenta na GUI.
 *
 * @author Pablo F. L.
 * @version 1.0.0.12
 * @since 2025
 * Última modificação: 14/09/2025 - Ajuste para padrão de projetos MVVM
 */

package src.view;

import java.math.BigDecimal;
import java.sql.SQLException;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import src.app.BlackjackSlot;
import src.viewmodel.ViewModel;


public class View {
    private ViewModel viewModel;
    private Aposta aposta;
    private SplitFlap splitFlap;
    private CardPlayers cardPlayers;
    private ImageView background; //background da aplicação
    private ImageView imageButtonNewRound; // IMAGEM botao de nova partida
    private Button buttonNewRound; // botao de nova partida
    private Alavanca alavancaPlayer01; //alavanca do jogador 1
    private Alavanca alavancaPlayer02; //alavanca do jogador 2
    private Reel reel1, reel2, reel3; //Objetos que formam os elementos visuais dos rolos da blackjack slot.

    
    public View(Pane root){
        background = new ImageView(new Image("file:recursos/BACKGROUND.png")); //background principal da aplicação onde ficam os rolos e alavancas
        background.setLayoutX(BlackjackSlot.RES_FULLHD_X / 4); // posiciona o background ao centro da tela

        viewModel = new ViewModel(); //classe que conecta a View ao Model e define a lógica da aplicação.
        aposta = new Aposta(); 
        splitFlap = new SplitFlap();
        cardPlayers = new CardPlayers();
        alavancaPlayer01 = new Alavanca(680, 765); 
        alavancaPlayer02 = new Alavanca(1220, 765);
        reel1 = new Reel(viewModel, 0, BlackjackSlot.POS_REEL_1+(BlackjackSlot.RES_FULLHD_X / 4));
        reel2 = new Reel(viewModel, 1, BlackjackSlot.POS_REEL_2+(BlackjackSlot.RES_FULLHD_X / 4)); 
        reel3 = new Reel(viewModel, 2, BlackjackSlot.POS_REEL_3+(BlackjackSlot.RES_FULLHD_X / 4));

        


        /*
        * Configurar botão buttonNewRound.
        * 
        * 
        */
        imageButtonNewRound = new ImageView(new Image("file:recursos/button-new-round.png")); //imagem do botão NEW ROUND
        buttonNewRound = new Button();
        buttonNewRound.setLayoutX(800);
        buttonNewRound.setLayoutY(745);
        buttonNewRound.setGraphic(imageButtonNewRound);
        buttonNewRound.setStyle("-fx-background-color: transparent;"); //CSS pra remover fundo branco do botão
        buttonNewRound.setOnAction(event -> {
            aposta.showBetScreen(); //mostra a tela de apostas - tela onde deve inserir o valor $ para jogar.
        }); 



        /*
        * Configurar botão buttonOK e buttonBACK da tela de apostas (Aposta.java).
        * 
        * 
        */
        aposta.getButtonOK().setOnAction(viewModel.actionButtonOKProperty().get()); // binding
        //aposta.getButtonBACK().setOnAction(viewModel.actionButtonBACKProperty().get()); // binding
        viewModel.isEnableRound().addListener(obs -> {
            if(viewModel.isEnableRound().get()){ //true = usuario pressionou buttonOK
                preConfigInitRound(); //realiza as cinfigurações iniciais do round.

            }
        });

        aposta.getButtonBACK().setOnAction(e -> { //usuario pressionou buttonBACK
            aposta.hideBetScreen();
            aposta.hideEmpateEstouroScreen(); /// esconde a tela de EMPATE
        });



        /*
        * Configurar spinner spinnerMakeBet (Aposta.java).
        * 
        * 
        */
        viewModel.setApostaRealizada(aposta.getSpinnerMakeBet().getValue()); // inicializa o spinner com um valor.
        aposta.getSpinnerMakeBet().valueProperty().addListener((obs, oldValue, newValue) -> {// Atualiza a aposta sempre que o valor no spinner mudar
            viewModel.setApostaRealizada(newValue);
        });



        /*
         * Alavancas
         * 
         * 
        */
        //desabilita as alavancas inicialmente. 
        alavancaPlayer01.getAlavancaButton().setDisable(true); 
        alavancaPlayer02.getAlavancaButton().setDisable(true);
        //conectando os botões a suas respectivas ações
        alavancaPlayer01.getAlavancaButton().setOnAction(e -> { //executa a jogada do player01
            highlights(false, null); //desabilita as cartas em destaque da jogada anterior.
            alavancaPlayer01.getAlavancaButton().setMouseTransparent(true); // "desabilita" a alavanca 1 na GUI - metodo setMouseTransparent() ignora eventos de mouse e evita transparencia como visto em setDisable().
            viewModel.verificaResultadoJogada(); // gera os resultados para serem processados na View.
            splitFlap.setNumeroPlacar(viewModel.isPlacarP1()); //atualiza o valor a ser processado no painel split-flap ao final da jogada do player 1
            executaJogada(alavancaPlayer01); // executa as animações na GUI.
        }); 
        alavancaPlayer02.getAlavancaButton().setOnAction(e -> { //executa a jogada do player02
            highlights(false, null); 
            alavancaPlayer02.getAlavancaButton().setMouseTransparent(true); //desabilita alavanca 2
            viewModel.verificaResultadoJogada();
            splitFlap.setNumeroPlacar(viewModel.isPlacarP2()); 
            executaJogada(alavancaPlayer02);
        });
            
        //adicionando listeners/observers
        viewModel.alavancaStatusProperty().addListener((obs, oldVal, newVal) -> {
            System.out.println("[SISTEMA]: O status da alavanca mudou para '"+newVal+"'");
            alavancaPlayer02.getAlavancaButton().setDisable(false); //habilita alavanca player 02
            splitFlap.setStatusRound(!viewModel.isAlavancaStatus()); //define o jogador que terá seu painel Split-Flap atualizado.
            splitFlap.onReelsFinished.run(); //aciona o evento que atualiza o placar/letreiros no painel Split-Flap.
            if(viewModel.getResultadoSoma() >= 22){// efeitos destacando os 3 numeros sorteados nas Reels com um LED em seu contorno.
                highlights(true, Color.RED);
            }else{
                highlights(true, Color.AQUAMARINE);
            }
            
            if(viewModel.isAlavancaStatus()){ //faz a animação reversa pra Alavanca voltar a sua posição original quando ambos os jogadores já puxaram a alavanca
                alavancaPlayer01.updateInfoAlavanca();
                alavancaPlayer02.updateInfoAlavanca();
                //desbloqueia alavancas
                alavancaPlayer01.getAlavancaButton().setMouseTransparent(false);
                alavancaPlayer02.getAlavancaButton().setMouseTransparent(false);
                // desbloqueando botão NEW ROUND.
                buttonNewRound.setDisable(false);
                viewModel.getShowWonPlayer().run(); //verifica quem venceu e chama as animações relacionadas
                cardPlayers.activateCard(viewModel.isCodeVictory()); //acende os LEDs do jogador vencedor e perdedor
                System.out.println("[SISTEMA]: Alavancas bloqueadas!\n[SISTEMA]: Botão 'New Round' desbloqueado!");
                //if(!viewModel.isAnotherRound()){ não é seguro usar o valor de 'anotherRound' pois nao se tem controle de como está a fila de execução do Listener que observa mudanças nela.
                if(viewModel.getStatus().equals("FINALIZADA")){//inserir na tabela o status de Finalizada apenas quando nao houver empate nem estouro.
                    String vencedor;
                    if(viewModel.isCodeVictory() == 1){ 
                        vencedor = "Player 2";
                    }else{
                        vencedor = "Player 1";
                    }
                    
                    try{
                        viewModel.getBlackJackSlotDB().insertIntoTable(
                            viewModel.getStatus(),
                            viewModel.getValorPremio(), 
                            viewModel.getLucroPremio(), 
                            viewModel.isPlacarP1(), 
                            viewModel.isPlacarP2(),
                            vencedor
                        ); 
                    }catch(SQLException e){
                        System.out.println("[SISTEMA]: ERRO 1 em View.java - "+e.getMessage());
                    }
                }
                viewModel.isEnableRound().set(false); //desabilita o round.
                viewModel.setMatchInProgress(false); // partida finalizada.
            }else{
                Sounds.play("first_reel");
            }
            
        });

        /*
         * Verificação de empate ou estouro
         * 
         * 
        */
        viewModel.anotherRoundProperty().addListener(obs -> { //listener pra ser acionado quando anotherRound em Players.java for "true".
            if(viewModel.isAnotherRound()){ //se houver empate. ATENÇÃO: Não confundir 'anotherRound' com 'enableRound'.
                //pause de alguns segundos pra mostrar ao usuario o resultado. Que houve empate.
                PauseTransition delay = new PauseTransition(Duration.millis(3500)); //3.5 segundos.
                PauseTransition delay2 = new PauseTransition(Duration.millis(5000)); //5 segundos.

                delay.setOnFinished(e -> {
                    aposta.showEmpateEstouroScreen(viewModel.getBusted_Or_Draw()); //mostra a tela de empate ou estouro.
                    delay2.play(); 
                }); 
                delay.play();

                delay2.setOnFinished(e -> {
                    aposta.hideEmpateEstouroScreen();
                    aposta.getButtonOK().setDisable(false); //habilita momentaneamente pra executar fire()
                    aposta.getButtonOK().fire(); //executa uma nova partida.
                    aposta.getButtonOK().setDisable(true); //desabilita novamente.
                }); 
                try{
                    //inserir na tabela o status de empate ou estouro
                    viewModel.getBlackJackSlotDB().insertIntoTable(
                        viewModel.getStatus(),
                        viewModel.getValorPremio(), 
                        BigDecimal.ZERO, 
                        viewModel.isPlacarP1(), 
                        viewModel.isPlacarP2(),
                        null
                    ); 
                }catch(SQLException e){
                    System.out.println("[SISTEMA]: ERRO 2 em View.java - "+e.getMessage());
                }

                viewModel.setAnotherRound(false); //reinicializa variavel de empate/estouro
            }
        });


        /*
         * Objetos visuais dos rolos da Blackjack Slot.
         * 
         * 
        */
        // Aguardamos o JavaFX concluir o layout das VBox antes de acessar suas alturas reais.
        // Isso é necessário porque getBoundsInLocal() retorna 0 ou valores incorretos antes do layout estar pronto.
        // Usar Platform.runLater() garante que este bloco será executado após a fase de layout do JavaFX.
        Platform.runLater(() -> {
            reel1.getAlturaRolos();
            reel2.getAlturaRolos();
            reel3.getAlturaRolos(); 
        });  
        //redimensiona o tamanho das Reels
        reel1.setNewDimensions(BlackjackSlot.DIM_REEL_X * BlackjackSlot.RESIZE_RATIO, BlackjackSlot.DIM_REEL_Y * BlackjackSlot.RESIZE_RATIO);
        reel2.setNewDimensions(BlackjackSlot.DIM_REEL_X * BlackjackSlot.RESIZE_RATIO, BlackjackSlot.DIM_REEL_Y * BlackjackSlot.RESIZE_RATIO);
        reel3.setNewDimensions(BlackjackSlot.DIM_REEL_X * BlackjackSlot.RESIZE_RATIO, BlackjackSlot.DIM_REEL_Y * BlackjackSlot.RESIZE_RATIO);
        
          

        /*
         * Inserção dos objetos na interface em ordem.
         * [ATENÇÃO]: A ordem com que os objetos são inseridos na interface é muito importante para um não sobrepor o outro e ocultar efeitos e demais elementos gráficos.
         * 
         */
        //insere os rolos 
        root.getChildren().addAll(
            reel1.get_rolo_inferior(), reel1.get_rolo_superior(),
            reel2.get_rolo_inferior(), reel2.get_rolo_superior(),
            reel3.get_rolo_inferior(), reel3.get_rolo_superior()
            );
        
        //insere a 2ª imagem de background
        root.getChildren().add(background);

        //insere as imagens dos botoes
        root.getChildren().addAll(
            alavancaPlayer01.getbaseAlavancaIMG(), alavancaPlayer01.getoffBaseAlavancaIMG(), alavancaPlayer01.getAlavancaButton(), alavancaPlayer01.getoffAlavancaIMG(),
            alavancaPlayer02.getbaseAlavancaIMG(), alavancaPlayer02.getoffBaseAlavancaIMG(), alavancaPlayer02.getAlavancaButton(), alavancaPlayer02.getoffAlavancaIMG(),
            buttonNewRound
        );

        //insere os letreiros - PLACAR
        root.getChildren().addAll(
            splitFlap.getEixoGiratorio(),
            splitFlap.getLetreiroCentral(),
            splitFlap.getLetreiro1(0), splitFlap.getLetreiro1(1), splitFlap.getLetreiro1(2),
            splitFlap.getLetreiro1(3), splitFlap.getLetreiro1(4), splitFlap.getLetreiro1(5),
            splitFlap.getLetreiro1(6), splitFlap.getLetreiro1(7), splitFlap.getLetreiro1(8),
            splitFlap.getLetreiro1(9),

            splitFlap.getLetreiro2(0), splitFlap.getLetreiro2(1), splitFlap.getLetreiro2(2),
            splitFlap.getLetreiro2(3), splitFlap.getLetreiro2(4), splitFlap.getLetreiro2(5),
            splitFlap.getLetreiro2(6), splitFlap.getLetreiro2(7), splitFlap.getLetreiro2(8),
            splitFlap.getLetreiro2(9), 

            splitFlap.getLetreiro3(0), splitFlap.getLetreiro3(1), splitFlap.getLetreiro3(2),
            splitFlap.getLetreiro3(3), splitFlap.getLetreiro3(4), splitFlap.getLetreiro3(5),
            splitFlap.getLetreiro3(6), splitFlap.getLetreiro3(7), splitFlap.getLetreiro3(8),
            splitFlap.getLetreiro3(9),

            splitFlap.getLetreiro4(0), splitFlap.getLetreiro4(1), splitFlap.getLetreiro4(2),
            splitFlap.getLetreiro4(3), splitFlap.getLetreiro4(4), splitFlap.getLetreiro4(5),
            splitFlap.getLetreiro4(6), splitFlap.getLetreiro4(7), splitFlap.getLetreiro4(8),
            splitFlap.getLetreiro4(9)
        );

        //insere os letreiros - VALOR DE APOSTA
        root.getChildren().addAll(
            splitFlap.getEixoGiratorio2(),
            splitFlap.getLetreiroAposta1(0), splitFlap.getLetreiroAposta1(1), splitFlap.getLetreiroAposta1(2),
            splitFlap.getLetreiroAposta1(3), splitFlap.getLetreiroAposta1(4), splitFlap.getLetreiroAposta1(5),
            splitFlap.getLetreiroAposta1(6), splitFlap.getLetreiroAposta1(7), splitFlap.getLetreiroAposta1(8),
            splitFlap.getLetreiroAposta1(9), splitFlap.getLetreiroAposta1(10), splitFlap.getLetreiroAposta1(11),

            splitFlap.getLetreiroAposta2(0), splitFlap.getLetreiroAposta2(1), splitFlap.getLetreiroAposta2(2),
            splitFlap.getLetreiroAposta2(3), splitFlap.getLetreiroAposta2(4), splitFlap.getLetreiroAposta2(5),
            splitFlap.getLetreiroAposta2(6), splitFlap.getLetreiroAposta2(7), splitFlap.getLetreiroAposta2(8),
            splitFlap.getLetreiroAposta2(9), splitFlap.getLetreiroAposta2(10), splitFlap.getLetreiroAposta2(11),

            splitFlap.getLetreiroAposta3(0), splitFlap.getLetreiroAposta3(1), splitFlap.getLetreiroAposta3(2),
            splitFlap.getLetreiroAposta3(3), splitFlap.getLetreiroAposta3(4), splitFlap.getLetreiroAposta3(5),
            splitFlap.getLetreiroAposta3(6), splitFlap.getLetreiroAposta3(7), splitFlap.getLetreiroAposta3(8),
            splitFlap.getLetreiroAposta3(9), splitFlap.getLetreiroAposta3(10), splitFlap.getLetreiroAposta3(11),

            splitFlap.getLetreiroAposta4(0), splitFlap.getLetreiroAposta4(1), splitFlap.getLetreiroAposta4(2),
            splitFlap.getLetreiroAposta4(3), splitFlap.getLetreiroAposta4(4), splitFlap.getLetreiroAposta4(5),
            splitFlap.getLetreiroAposta4(6), splitFlap.getLetreiroAposta4(7), splitFlap.getLetreiroAposta4(8),
            splitFlap.getLetreiroAposta4(9), splitFlap.getLetreiroAposta4(10), splitFlap.getLetreiroAposta4(11),

            splitFlap.getLetreiroAposta5(0), splitFlap.getLetreiroAposta5(1), splitFlap.getLetreiroAposta5(2),
            splitFlap.getLetreiroAposta5(3), splitFlap.getLetreiroAposta5(4), splitFlap.getLetreiroAposta5(5),
            splitFlap.getLetreiroAposta5(6), splitFlap.getLetreiroAposta5(7), splitFlap.getLetreiroAposta5(8),
            splitFlap.getLetreiroAposta5(9), splitFlap.getLetreiroAposta5(10), splitFlap.getLetreiroAposta5(11),

            splitFlap.getLetreiroAposta6(0), splitFlap.getLetreiroAposta6(1), splitFlap.getLetreiroAposta6(2),
            splitFlap.getLetreiroAposta6(3), splitFlap.getLetreiroAposta6(4), splitFlap.getLetreiroAposta6(5),
            splitFlap.getLetreiroAposta6(6), splitFlap.getLetreiroAposta6(7), splitFlap.getLetreiroAposta6(8),
            splitFlap.getLetreiroAposta6(9), splitFlap.getLetreiroAposta6(10), splitFlap.getLetreiroAposta6(11),

            splitFlap.getLetreiroAposta7(0), splitFlap.getLetreiroAposta7(1), splitFlap.getLetreiroAposta7(2),
            splitFlap.getLetreiroAposta7(3), splitFlap.getLetreiroAposta7(4), splitFlap.getLetreiroAposta7(5),
            splitFlap.getLetreiroAposta7(6), splitFlap.getLetreiroAposta7(7), splitFlap.getLetreiroAposta7(8),
            splitFlap.getLetreiroAposta7(9), splitFlap.getLetreiroAposta7(10), splitFlap.getLetreiroAposta7(11)
        );
        
        //insere as placas contendo os LEDs do player vitorioso.
        root.getChildren().addAll(
            cardPlayers.getPlateCardPlayer01(), cardPlayers.getPlateCardPlayer02(), 
            cardPlayers.getLED1(), cardPlayers.getLED2(), 
            cardPlayers.getLEDCardPlayer01(), cardPlayers.getLEDCardPlayer02()
        );

        //insere elementos de leitura de valores para etapa de fazer apostas.
        root.getChildren().addAll(
            aposta.getBackground(), aposta.getBackgroundBannerInfo(), aposta.getBackgroundBannerEmpate(), aposta.getBackgroundBannerEstouro(),
            aposta.getSpinnerMakeBet(), aposta.getButtonOK(), aposta.getButtonBACK(),
            SceneEffects.getTexto()
        );
    }








    /**
     * Faz as preparações e habilita uma nova partida.
     *
     * @param 
    */
    public void preConfigInitRound() {
        System.out.println("[SISTEMA]: iniciando uma nova partida...");
        viewModel.setMatchInProgress(true); //identifica que há uma partida em andamento - embora nao seja usada atualmente.
        aposta.hideBetScreen(); // esconde a tela de apostas.
        cardPlayers.desativar(); //desativa a animação do LED caso já tenha rodadas jogadas.
        splitFlap.setDigitosPlacar(viewModel.configDigitosSplitFlap(splitFlap.getQtdLetreiros())); //calcula quantidade de digitos a serem mostrados no painel split-flap
        splitFlap.onBetCompleted.run(); //executa a animação split flap que mostra a quantia apostada.
        highlights(false, null); //desabilita as cartas em destaque da jogada anterior.
        Sounds.play("button"); //som do button
        SceneEffects.pressButton(buttonNewRound); //animação de botão sendo pressionado.
        buttonNewRound.setDisable(true); //desabilita o botão NEW ROUND até que a partida atual tenha terminado.
        alavancaPlayer01.getAlavancaButton().setDisable(false); //habilita a alavanca do player 01.
    }


    /**
     * Executa a jogada para um jogador. Dentre as principais ações: Sorteia cartas, calcula placar, executa animação das Reels.
     *
     * @param alavancaJogador Alavanca do jogador.
    */
    public void executaJogada(Alavanca alavancaJogador) {
        Sounds.play("reel_start"); //som de inicio dos rolos
        alavancaJogador.getAlavancaAnimationON().play(); // Executa a animação da alavanca ON.
        // Inicia os rolos com delay progressivo
        PauseTransition delay1 = new PauseTransition(Duration.millis(0)); // Sem delay para o primeiro rolo
        PauseTransition delay2 = new PauseTransition(Duration.millis(500)); // Delay de 500ms para o segundo começar a girar
        PauseTransition delay3 = new PauseTransition(Duration.millis(1000)); // Delay de 1000ms para o terceiro começar a girar
        delay1.setOnFinished(e -> reel1.start()); //start() faz o rolo começar a girar
        delay2.setOnFinished(e -> reel2.start());
        delay3.setOnFinished(e -> reel3.start()); 
        delay1.play();
        delay2.play();
        delay3.play();
        //setAlavancaStatus(!isAlavancaStatus()); //inverte o valor booleano da alavanca habilitando o próximo player - esse trecho deve ser executado ao final da reel3 terminar seu giro.
        
    }
     
    /**
     * Insere e remove efeitos para destacar os simbolos sorteados no jogo. 
     *
     * @param bool true = insere efeitos | false = remove efeitos.
     * @param cor cor dos efeitos.
    */
    public void highlights(boolean bool, Color color){
        int idReel1 = viewModel.getCartas().getCarta(reel1.getId());
        int idReel2 = viewModel.getCartas().getCarta(reel2.getId());
        int idReel3 = viewModel.getCartas().getCarta(reel3.getId());
        if(bool){
            // efeitos destacando os 3 numeros sorteados nas Reels
            SceneEffects.efeitoDropShadow(reel1.getViews2()[idReel1], color, 40.0, 0.5);
            SceneEffects.efeitoDropShadow(reel2.getViews2()[idReel2], color, 40.0, 0.5);
            SceneEffects.efeitoDropShadow(reel3.getViews2()[idReel3], color, 40.0, 0.5);
        }else{
            // remove o efeito
            reel1.getViews2()[idReel1].setEffect(null);
            reel2.getViews2()[idReel2].setEffect(null);
            reel3.getViews2()[idReel3].setEffect(null);
        }
    }

}
