/**
 * Componente visual que representa os rolos na interface gráfica da aplicação
 *
 * @author Pablo F. L.
 * @version 1.0.0.12
 * @since 2025
 * Última modificação: 14/09/2025 - Ajuste para padrão de projetos MVVM
 */

package src.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import src.viewmodel.ViewModel;

public class Reel {
    private int id;
    private ViewModel viewModel;
    private static double ALTURA_ROLO_INFERIOR;
    private static double ALTURA_ROLO_SUPERIOR;
    private ImageView[] views1;
    private ImageView[] views2;
    private VBox rolo_inferior; //Container que agrupará os simbolos. Enquanto um conteiner desce o outro é posicionado acima dele, dando a sensação de serem únicos.
    private VBox rolo_superior; 
    private Timeline spinAnimation;
    private static final double MAX_SPEED = 40.0; // Velocidade máxima dos rolos
    private static final double ACCELERATION = 0.2; // Taxa de aceleração
    private static final double DECELERATION = 0.2; // Taxa de desaceleração
    private static final double CONST_INTERVALO = 14.1; // representa um intervalo que a coord. Y de um simbolo/imagem precisa estar para começar a desacelerar. Alterar o valor também ajusta a posição dos simbolos na interface
    private boolean slowingDown = false;
    private double scrollSpeed = 1; // atributos para controlar a velocidade dos rolos da slot machine
    private double yCoord_current=0;
    private boolean enable_deceleration = true;
    private static boolean[] enable_rotation_stop = {true, false, false, false}; //static pois essa variavel booleana controlará quando a proxima reel poderá parar em seu respectivo simbolo, por isso ela precisa ser visível para todas as instancias de Reel. 
    private static double pos_base; //static pois todas as instancias de Reel devem conhecer seu valor. Armazena a posição de parada do 1º Reel.
    private double diferencial, pos_atual;

    public Reel(ViewModel viewModel, int id, int coord_y) {
        this.id = id;
        this.viewModel = viewModel;

        // Carrega as imagens dos símbolos
        Image[] symbols = {
            new Image("file:recursos/symbol1.png"),
            new Image("file:recursos/symbol2.png"),
            new Image("file:recursos/symbol3.png"),
            new Image("file:recursos/symbol4.png"),
            new Image("file:recursos/symbol5.png"),
            new Image("file:recursos/symbol6.png"),
            new Image("file:recursos/symbol7.png"),
            new Image("file:recursos/symbol8.png"),
            new Image("file:recursos/symbol9.png"),
            new Image("file:recursos/symbol10.png"),
            new Image("file:recursos/symbol11.png"),
            new Image("file:recursos/symbol12.png"),
            new Image("file:recursos/symbol13.png")
            
        };
        
        
        // Criar as VBox para os símbolos
        views1 = new ImageView[symbols.length];
        views2 = new ImageView[symbols.length];
        
        //preenchendo as ImageViews com as imagens carregadas.
        for (int i = 0; i < symbols.length; i++) { 
            views1[i] = new ImageView(symbols[i]);
            views2[i] = new ImageView(symbols[i]);
        }
        
        rolo_inferior = new VBox(10, views1);//inserindo imagens nas Vboxes
        rolo_superior = new VBox(10, views2);
        
        rolo_inferior.setLayoutX(coord_y);
        rolo_superior.setLayoutX(coord_y);
        rolo_inferior.setTranslateY(-600);

        // OBS: esta Timeline mistura lógica e UI.
        // Manter aqui para simplificar, pois separar em MVVM puro 
        // exigiria abstrações complexas que não trazem ganho real.
        spinAnimation = new Timeline( //cria a animação
            new KeyFrame(Duration.millis(5), e -> {
                updatePosition(scrollSpeed); //atualiza a posição dos objetos na GUI.

                // Fase de aceleração até atingir a velocidade máxima
                if (!slowingDown) {
                    if (scrollSpeed < MAX_SPEED) {
                        scrollSpeed += ACCELERATION;
                    } else {
                        slowingDown = true; // Começa a desacelerar após atingir a velocidade máxima
                    }
                 
                } else { // Fase de desaceleração
                    if (scrollSpeed > 0) {
                        if(scrollSpeed <= CONST_INTERVALO && enable_deceleration){ //quando estiver entre 0 e 5 mantém a velocidade até chegar no simbolo selecionado

                            //para simplificar, os simbolos serão selecionados apenas do rolo_superior (views2) já que ele contém os mesmos simbolos do rolo_inferior. 
                            //o codigo abaixo é identificado a coord(y) atual da imagem/symbool dentro de views2 que foi sorteada na interface grafica
                            // "id" é o identificador da roda a girar.
                            yCoord_current = getPosYSymbolDrawn(viewModel.getCartas().getCarta(id));
                            if (yCoord_current >= 0 && yCoord_current <= CONST_INTERVALO){ //verifica se a coordenada Y do symbol sorteado se encontra entre 0px e (CONST_INTERVALO)px no cenário para começar a desacelerar.
                                System.out.println("[SISTEMA]: A imagem " + (viewModel.getCartas().getCarta(id)+1) + " está na coordenada Y especificada. Iniciando desaceleração do rolo "+id+".");
                                enable_deceleration = false; // habilita a desaceleração.
                                scrollSpeed = CONST_INTERVALO; //arredonda
                                Sounds.play("reel_stop");
                            } 
                        }else{
                            if(enable_rotation_stop[id]){ //espera a instancia de reel atual parar, para só então permitir a próxima.
                                scrollSpeed -= DECELERATION; //desacelera até parar de girar por completo
                            }
                        }
                    } else {
                        updatePosition(-20);//faz deslocar -20px pra cima quando para, dando a sensação de um mecanismo real.
                        
                        if(enable_rotation_stop[1] || enable_rotation_stop[2]){ // só executa quando estiver girando a 2ª e 3ª Reel
                            //pra corrigir pequenos desalinhamentos na interface entre os simbolos, usarei a posição Y do símbolo do primeiro rolo (Reel) como base para os símbolos dos demais rolos.
                            
                            /*pos_base = SlotMachine.getReel(id-1).views2[cartas.getCarta(id-1)].localToScene(views2[cartas.getCarta(id-1)].getBoundsInLocal()).getMinY();
                            pos_atual = SlotMachine.getReel(id).views2[cartas.getCarta(id)].localToScene(views2[cartas.getCarta(id)].getBoundsInLocal()).getMinY();
                            diferencial = pos_base - pos_atual;*/
                            pos_atual = views2[viewModel.getCartas().getCarta(id)].localToScene(views2[viewModel.getCartas().getCarta(id)].getBoundsInLocal()).getMinY();
                            diferencial = pos_base - pos_atual;
                            updatePosition(diferencial); //atualiza a posição dos objetos na GUI.
                             
                        } else{ // só executa quando estiver girando a 1º Reel - **verificar possiveis bugs já que enable_rotation_stop tem 4 indices.**
                            pos_base = views2[viewModel.getCartas().getCarta(id)].localToScene(views2[viewModel.getCartas().getCarta(id)].getBoundsInLocal()).getMinY(); //valor de referência conhecido globalmente entre instancias de ReelView
                        }

                        stop(); // para a animação quando a velocidade chega a zero
                        enable_rotation_stop[id+1] = true; //habilita a próxima reel a parar.
                        enable_deceleration = true;
                        slowingDown = false;
                    }
                }
                
                // Reposicionamento dos rolos quando saírem da tela
                if (rolo_inferior.getTranslateY() >= 1000) {
                    rolo_inferior.setTranslateY(rolo_superior.getTranslateY() - ALTURA_ROLO_INFERIOR);// A posição ATUAL do rolo_superior na tela menos a ALTURA TOTAL do rolo_inferior.
                }
                if (rolo_superior.getTranslateY() >= 1000) {
                    rolo_superior.setTranslateY(rolo_inferior.getTranslateY() - ALTURA_ROLO_SUPERIOR);
                }
            })
        );

        spinAnimation.setCycleCount(Timeline.INDEFINITE); //animação se repete indefinidamente
        
    }

    /**
     * Executa a animação dos rolos.
     *
     * @param 
    */
    public void start() {
        spinAnimation.play(); 
    }

    /**
     * interrompe a animação dos rolos.
     *
     * @param 
    */
    public void stop() {
        spinAnimation.stop(); 
        scrollSpeed = 1;
        if(enable_rotation_stop[2]){ //esse bloco só executa enquanto a reel3 (última reel) já estiver parada.
            //SlotMachine.round = !SlotMachine.round; //habilita a segunda alavanca.
            viewModel.setAlavancaStatus(!viewModel.isAlavancaStatus());
            
            enable_rotation_stop[0] = true;
            enable_rotation_stop[1] = false;
            enable_rotation_stop[2] = false;
            //o quarto índice não é usado. Existe apenas pra evitar erro de index out of context.
            
            Sounds.stop("reel_stop");
            Sounds.stop("reel_start");

        }

    }

    /**
     * Getter do identificador (Id) da Reel.
     *
     * @param 
    */
    public int getId(){ return id; }

    /**
     * Getter do vetor de ImageView (views1) que contém os simbolos do rolo inferior.
     *
     * @param 
    */
    public ImageView[] getViews1() { return views1; }

    /**
     * Getter do vetor de ImageView (views2) que contém os simbolos do rolo superior.
     *
     * @param 
    */
    public ImageView[] getViews2() { return views2; }

    /**
     * Obtém a altura total do conteiner com os simbolos que representa o rolo (inferior e superior) da slot machine.
     * E posiciona o rolo_superior acima do rolo_inferior.
     * @param 
    */
    public void getAlturaRolos(){ 
        ALTURA_ROLO_INFERIOR = rolo_inferior.getBoundsInLocal().getHeight() + 10; // obtendo a altura total das imagens inseridas na vbox.
        ALTURA_ROLO_SUPERIOR = rolo_superior.getBoundsInLocal().getHeight() + 10;
        rolo_superior.setTranslateY(rolo_inferior.getTranslateY() - ALTURA_ROLO_SUPERIOR); // posiciona o rolo_superior acima do rolo_inferior
    }

    /**
     * Atualiza a posição do eixo y dos rolos superior e inferior na GUI.
     *
     * @param acceleration Constante de velocidade de movimento ao longo do eixo y.
    */
    public void updatePosition(double acceleration){
        rolo_inferior.setTranslateY(rolo_inferior.getTranslateY() + acceleration);
        rolo_superior.setTranslateY(rolo_superior.getTranslateY() + acceleration);
    }

    /**
     * Obtém a coord. Y do simbolo sorteado no jogo.
     *
     * @param idx indice da carta sorteada em ImageView[] views2
    */
    public double getPosYSymbolDrawn(int idx){
        return views2[idx].localToScene(views2[idx].getBoundsInLocal()).getMinY();
    }

    /**
     * Define nova dimensão para as imagens do vetor de imagens views1 e views2.
     *
     * @param 
    */
    public void setNewDimensions(double x, double y){
        for (ImageView imagem : views1) { //rolo_inferior
            imagem.setFitWidth(x);  // Define a nova largura
            imagem.setFitHeight(y); // Define a nova altura
            imagem.setPreserveRatio(true); //preserva a textura real da imagem pra não perder pixels nos redimensionamentos. 
        }
        
        for (ImageView imagem : views2) { //rolo_superior
            imagem.setFitWidth(x);
            imagem.setFitHeight(y);
            imagem.setPreserveRatio(true);
        }
    }

    /**
     * Obtém o rolo inferior.
     *
     * @param 
    */
    public VBox get_rolo_inferior() { return rolo_inferior;}

    /**
     * Obtém o rolo superior.
     *
     * @param 
    */
    public VBox get_rolo_superior() { return rolo_superior;}
}
