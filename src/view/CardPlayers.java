/**
 * Componente visual que representa as placas com LEDs dos jogadores.
 *
 * @author Pablo F. L.
 * @version 1.0.0.12
 * @since 2025
 * Última modificação: 14/09/2025 - Ajuste para padrão de projetos MVVM
*/

package src.view;

import src.app.BlackjackSlot;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Shape;
import javafx.util.Duration;

public class CardPlayers {
    private ImageView plateCardPlayer01;
    private ImageView plateCardPlayer02;
    private ImageView LEDCardPlayer01;
    private ImageView LEDCardPlayer02;
    private Shape LED[];
    private Color winColor = Color.web("#00FF33"); // Verde vibrante, estilo LED
    private Color looseColor = Color.web("#FF1C00"); // Vermelho vibrante e com tom de alerta
    private Color drawColor = Color.web("#FFD700"); // cor de empate
    
    //animação
    private Timeline timeline;
    private Timeline timeline2;
    
    public CardPlayers(){
        // placa com os nomes dos Player 1 e Player 2
        plateCardPlayer01 = new ImageView("file:recursos/plate-player1.png");
        plateCardPlayer02 = new ImageView("file:recursos/plate-player2.png");
        //posicionando
        plateCardPlayer01.setLayoutX(BlackjackSlot.RES_FULLHD_X - 1365);
        plateCardPlayer01.setLayoutY(BlackjackSlot.RES_FULLHD_Y - 995);
        plateCardPlayer02.setLayoutX(BlackjackSlot.RES_FULLHD_X - 620);
        plateCardPlayer02.setLayoutY(BlackjackSlot.RES_FULLHD_Y - 995);
        //redimensionando imagens
        plateCardPlayer01.setFitHeight(0.45 * plateCardPlayer01.getImage().getHeight());
        plateCardPlayer01.setFitWidth(0.45 * plateCardPlayer01.getImage().getWidth());
        plateCardPlayer02.setFitHeight(0.45 * plateCardPlayer02.getImage().getHeight());
        plateCardPlayer02.setFitWidth(0.45 * plateCardPlayer02.getImage().getWidth());
        
        //Imagem do LED
        LEDCardPlayer01 = new ImageView("file:recursos/led.png");
        LEDCardPlayer02 = new ImageView("file:recursos/led.png");

        LEDCardPlayer01.setLayoutX(BlackjackSlot.RES_FULLHD_X - 1365);
        LEDCardPlayer01.setLayoutY(BlackjackSlot.RES_FULLHD_Y - 995);
        LEDCardPlayer02.setLayoutX(BlackjackSlot.RES_FULLHD_X - 620);
        LEDCardPlayer02.setLayoutY(BlackjackSlot.RES_FULLHD_Y - 995);
        
        LEDCardPlayer01.setFitHeight(0.45 * plateCardPlayer01.getImage().getHeight());
        LEDCardPlayer01.setFitWidth(0.45 * plateCardPlayer01.getImage().getWidth());
        LEDCardPlayer02.setFitHeight(0.45 * plateCardPlayer02.getImage().getHeight());
        LEDCardPlayer02.setFitWidth(0.45 * plateCardPlayer02.getImage().getWidth());

        //luz do LED
        LED = new Shape[2];
        LED[0] = new Circle(11.0, Color.web("#00FF33")); //cria um circulo verde que irá representar o LED. A cor verde padrão é alterada em tempo de execução.
        LED[1] = new Circle(11.0, Color.web("#00FF33"));

        LED[0].setLayoutX(BlackjackSlot.RES_FULLHD_X - 1302);
        LED[0].setLayoutY(BlackjackSlot.RES_FULLHD_Y - 915);
        LED[1].setLayoutX(BlackjackSlot.RES_FULLHD_X - 557);
        LED[1].setLayoutY(BlackjackSlot.RES_FULLHD_Y - 915);

        LED[0].setVisible(false); //invisivel
        LED[1].setVisible(false); 

    }

    /**
     * 
     * @return A {@link ImageView} do card do jogador 1.
    */
    public ImageView getPlateCardPlayer01() { return plateCardPlayer01; }

    /**
     * 
     * @return A {@link ImageView} do card do jogador 2.
    */
    public ImageView getPlateCardPlayer02() { return plateCardPlayer02; }

    /**
     * 
     * @return A {@link ImageView} do LED do jogador 1.
    */
    public ImageView getLEDCardPlayer01() { return LEDCardPlayer01; }

    /**
     * 
     * @return A {@link ImageView} do LED do jogador 2.
    */
    public ImageView getLEDCardPlayer02() { return LEDCardPlayer02; }

    /**
     * 
     * @return Um {@link Shape} com um {@link Circle} verde, que representa o LED do jogador 1.
    */
    public Shape getLED1() { return LED[0]; }

    /**
     * 
     * @return Um {@link Shape} com um {@link Circle} verde, que representa o LED do jogador 2.
    */
    public Shape getLED2() { return LED[1]; }

    /**
     * Acende os LEDs presentes nos Cards dos jogadores 1 e 2.
     *
     * @param numberPlayer representa o número do jogador vencedor:
     * <ul>
     *   <li>{@code 0} → Jogador 1 venceu</li>
     *   <li>{@code 1} → Jogador 2 venceu</li>
     *   <li>{@code 2} → Empate</li>
     *   <li>{@code 3} → Estouro</li>
     * </ul>
    */
    public void activateCard(int numberPlayer) {
        LED[0].setVisible(true); //visivel
        LED[1].setVisible(true); 
        if(numberPlayer == 0){ //player 1 wins
            LED[numberPlayer].setFill(winColor); //cor vencedora - verde
            LED[numberPlayer+1].setFill(looseColor); //cor perdedora - vermelha
            SceneEffects.efeitoDropShadow(LED[numberPlayer], winColor, 50, 0.5);//efeito de LED translúcido
            SceneEffects.efeitoDropShadow(LED[numberPlayer+1], looseColor, 50, 0.5);
        }else if (numberPlayer == 1){ //player 2 wins
            LED[numberPlayer].setFill(winColor); //cor vencedora - verde
            LED[numberPlayer-1].setFill(looseColor); //cor perdedora - vermelha
            SceneEffects.efeitoDropShadow(LED[numberPlayer], winColor, 50, 0.5);//efeito de LED translúcido
            SceneEffects.efeitoDropShadow(LED[numberPlayer-1], looseColor, 50, 0.5);
        }else if (numberPlayer == 2){ // empate
            LED[0].setFill(drawColor); 
            LED[1].setFill(drawColor); 
            SceneEffects.efeitoDropShadow(LED[0], drawColor, 50, 0.5);
            SceneEffects.efeitoDropShadow(LED[1], drawColor, 50, 0.5); 
        }else{
            LED[0].setFill(looseColor); 
            LED[1].setFill(looseColor); 
            SceneEffects.efeitoDropShadow(LED[0], looseColor, 50, 0.5);
            SceneEffects.efeitoDropShadow(LED[1], looseColor, 50, 0.5);
        }
        
        ativarAnimacao();
    }

    /**
     * Desabilita a animação dos LEDs pulsando.
     * 
     * @param
    */
    public void desativar(){
        if (this.timeline != null) {
            this.timeline.stop(); // para a animação LED1
        }
        if (this.timeline2 != null) {
            this.timeline2.stop(); // para a animação LED2
        }
        
        LED[0].setEffect(null); //remove o efeito de DropShadow para simular um LED translúcido
        LED[1].setEffect(null);
        LED[0].setVisible(false); //invisivel
        LED[1].setVisible(false); 
    }

    /**
     * Ativa a animação dos LEDs pulsando.
     * 
     * @param
    */
    private void ativarAnimacao() {
        //animação LED1
        this.timeline = new Timeline( //cria uma nova animação
            new KeyFrame(Duration.ZERO, new KeyValue(LED[0].opacityProperty(), 1.0)),
            new KeyFrame(new Duration(500), new KeyValue(LED[0].opacityProperty(), 0.1)),
            new KeyFrame(new Duration(1000), new KeyValue(LED[0].opacityProperty(), 1.0))
        );
        this.timeline.setCycleCount(Timeline.INDEFINITE);
        this.timeline.setAutoReverse(true);
        this.timeline.play();

        //animação LED2
        this.timeline2 = new Timeline( //cria uma nova animação
            new KeyFrame(Duration.ZERO, new KeyValue(LED[1].opacityProperty(), 1.0)),
            new KeyFrame(new Duration(500), new KeyValue(LED[1].opacityProperty(), 0.1)),
            new KeyFrame(new Duration(1000), new KeyValue(LED[1].opacityProperty(), 1.0))
        );
        this.timeline2.setCycleCount(Timeline.INDEFINITE);
        this.timeline2.setAutoReverse(true);
        this.timeline2.play();
    }
    
}
