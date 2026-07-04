/**
 * Componente visual que representa as alavancas na interface gráfica da aplicação.
 *
 * @author Pablo F. L.
 * @version 1.0.0.12
 * @since 2025 
 * Última modificação: 14/09/2025 - Ajuste para padrão de projetos MVVM
 */

package src.view;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

public class Alavanca {
    private int POS_BUTTON_X;
    private int POS_BUTTON_Y;
    private Button alavancaButton;
    private ImageView baseAlavancaIMG;
    private ImageView onAlavancaIMG;
    private ImageView offBaseAlavancaIMG;
    private ImageView offAlavancaIMG;

    //animações do button - serão static pois só haverá uma animação para todas as instancias de Alavanca().
    public Timeline alavancaAnimationON = new Timeline();
    public Timeline alavancaAnimationOFF = new Timeline();
    
    public Alavanca(int COORD_X, int COORD_Y){

        POS_BUTTON_X = COORD_X; //posiciona a alavanca
        POS_BUTTON_Y = COORD_Y;
        
        Image[] imagens = { 
            new Image("file:recursos/BASE.png"),
            new Image("file:recursos/ON.png"),
            new Image("file:recursos/OFF-BASE.png"),
            new Image("file:recursos/OFF-LEVER.png")
        };
        
        //imagens da alavanca.
        baseAlavancaIMG = new ImageView(imagens[0]);
        onAlavancaIMG = new ImageView(imagens[1]);
        offBaseAlavancaIMG = new ImageView(imagens[2]);
        offAlavancaIMG = new ImageView(imagens[3]);
        
        
        alavancaButton = new Button(); //cria a alavanca.
        alavancaButton.setGraphic(offAlavancaIMG); //configura a imagem da alavanca OFF para ser o botão de START
        alavancaButton.setStyle("-fx-background-color: transparent;"); //CSS pra remover fundo branco do botão


        //____________________________________________________________________________ (ANIMAÇÕES) ____________________________________________________________________________________

        //animação da Alavanca indo de OFF -> ON
        alavancaAnimationON = new Timeline(
                new KeyFrame(Duration.millis(5), e -> { //animação dura 5 milisegundos
                    offAlavancaIMG.setTranslateY(offAlavancaIMG.getTranslateY() + 2); //desloca 2 pixels pra baixo (eixo y)
                })
        );
        
        alavancaAnimationON.setOnFinished(event -> {// Executa o código ao final da animação para trocar as imagens das Alavancas de OFF para ON
            offBaseAlavancaIMG.setVisible(false);
            offAlavancaIMG.setVisible(false);
            alavancaButton.setLayoutX(POS_BUTTON_X-28);
            alavancaButton.setLayoutY(POS_BUTTON_Y-20);
            alavancaButton.setGraphic(onAlavancaIMG);
        });



        // animação da Alavanca indo de ON -> OFF
        alavancaAnimationOFF = new Timeline(
                new KeyFrame(Duration.millis(5), e -> { //animação dura 5 milisegundos
                    offAlavancaIMG.setTranslateY(offAlavancaIMG.getTranslateY() + -2); //desloca 2 pixels pra cima (eixo y)
                })
        );
        
        alavancaAnimationOFF.setOnFinished(event -> {
            alavancaButton.setDisable(true); // bloqueia/desabilita o Button da alavanca que foi executada.
        });


        //_______________________________________________________________ (DEMAIS CONFIGURAÇÕES) _____________________________________________________________________________________
        //redimensiona o tamanho das imagens
        baseAlavancaIMG.setFitWidth(159); 
        baseAlavancaIMG.setFitHeight(261);
        onAlavancaIMG.setFitWidth(123);
        onAlavancaIMG.setFitHeight(198);
        offBaseAlavancaIMG.setFitWidth(123);
        offBaseAlavancaIMG.setFitHeight(198);
        offAlavancaIMG.setFitWidth(70);
        offAlavancaIMG.setFitHeight(71);
        // Atualiza os botões
        baseAlavancaIMG.setLayoutX(POS_BUTTON_X-39);
        baseAlavancaIMG.setLayoutY(POS_BUTTON_Y-50);
        offBaseAlavancaIMG.setLayoutX(POS_BUTTON_X-19);
        offBaseAlavancaIMG.setLayoutY(POS_BUTTON_Y-17);
        //animação se repete 70 vezes
        alavancaAnimationON.setCycleCount(40); 
        alavancaAnimationOFF.setCycleCount(40);
        // Atualiza os botões
        alavancaButton.setLayoutX(POS_BUTTON_X);
        alavancaButton.setLayoutY(POS_BUTTON_Y);
    }

    /**
     * Atualiza a posição da alavanca, modifica a imagem vinculada ao Button, torna visivel objetos na GUI e executa a animação da Alavanca voltando a posição de OFF.
     * 
     * @param
    */
    public void updateInfoAlavanca(){ 
        alavancaButton.setLayoutX(POS_BUTTON_X); 
        alavancaButton.setLayoutY(POS_BUTTON_Y);
        alavancaButton.setGraphic(offAlavancaIMG);
        offBaseAlavancaIMG.setVisible(true);
        offAlavancaIMG.setVisible(true);
        alavancaAnimationOFF.play(); //inicia a animação do botão OFF retornando a sua posição inicial
    }

    /**
     * Getter do Button que representa a Alavanca.
     * 
     * @param
    */
    public Button getAlavancaButton() { return alavancaButton; }

    /**
     * Getter da {@link ImageView} da base/moldura da Alavanca.
     * 
     * @param
    */
    public ImageView getbaseAlavancaIMG() { return baseAlavancaIMG; }

    /**
     * Getter da {@link ImageView} da Alavanca quando acionada.
     * 
     * @param
    */
    public ImageView getonAlavancaIMG() { return onAlavancaIMG; } // unico que não está inserido no Pane(), mas aparece devido estár vinculado ao "alavancaButton" quando usa "alavancaButton.setGraphic(onAlavancaIMG);"
    
    /**
     * Getter da {@link ImageView} da base da Alavanca sem estar acionada.
     * 
     * @param
    */
    public ImageView getoffBaseAlavancaIMG() { return offBaseAlavancaIMG; }

    /**
     * Getter da {@link ImageView} da Alavanca em estado STOP.
     * 
     * @param
    */
    public ImageView getoffAlavancaIMG() { return offAlavancaIMG; }

    /**
     * Getter da Animação {@link Timeline} da Alavanca ao ser acionada.
     * 
     * @param
    */
    public Timeline getAlavancaAnimationON() { return alavancaAnimationON; }

    /**
     * Getter da Animação {@link Timeline} da Alavanca voltando a posição original após ser acionada.
     * 
     * @param
    */
    public Timeline getAlavancaAnimationOFF() { return alavancaAnimationOFF; }
    

}
