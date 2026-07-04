/**
 * Componente visual que representa os Paineis Split-Flap dispostos na GUI.
 *
 * @author Pablo F. L.
 * @version 1.0.0.12
 * @since 2025
 * Última modificação: 14/09/2025 - Ajuste para padrão de projetos MVVM
 */

package src.view;

import javafx.animation.RotateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

public class SplitFlap {
    //CONSTANTES
    private static final double CONST_SPEED_PLACAR = 0.2; //velocidade com que o placar dos jogadores se atualiza com valores.
    private static final double CONST_SPEED_APOSTA = 0.05; //velocidade com que o placar com o valor da aposta se atualiza com valores.
    //LETREIROS PLACAR
    private ImageView[] letreiro1;
    private ImageView[] letreiro2;
    private ImageView[] letreiro3;
    private ImageView[] letreiro4;
    private ImageView letreiro_central; //sinal -
    //LETREIROS APOSTA
    private ImageView[] letreiroAposta1;
    private ImageView[] letreiroAposta2;
    private ImageView[] letreiroAposta3;
    private ImageView[] letreiroAposta4;
    private ImageView[] letreiroAposta5;
    private ImageView[] letreiroAposta6;
    private ImageView[] letreiroAposta7;
    //DEMAIS ATRIBUTOS
    private int add;
    public Runnable onReelsFinished;
    public Runnable onBetCompleted;
    private int numeroPlacar; //numero pra atualizar no placar
    private int qtdLetreiros = 7; //quantidade de digitos/letreiros de aposta. 7 implica que o valor máximo suportado é de 6 digitos + o digito "$", que daria: $ 999.999,00. Digitos decimais são desconsiderados na interface da aplicação.
    private int digitos[];
    private ImageView eixoGiratorio;
    private ImageView eixoGiratorio_2;
    private boolean statusRound;
    

    public SplitFlap(){

        //____________________________________________________________ (PAINEIS SPLIT-FLAP - PLACAR) ______________________________________________________________________
        eixoGiratorio = new ImageView(new Image("file:recursos/eixo-giratorio-splitflap.png")); // eixo de background para os paineis Split-Flap.
        eixoGiratorio.setLayoutX(688);
        eixoGiratorio.setLayoutY(122);

        Image[] imagens = {
            new Image("file:recursos/splitflap0.png"),
            new Image("file:recursos/splitflap1.png"),
            new Image("file:recursos/splitflap2.png"),
            new Image("file:recursos/splitflap3.png"),
            new Image("file:recursos/splitflap4.png"),
            new Image("file:recursos/splitflap5.png"),
            new Image("file:recursos/splitflap6.png"),
            new Image("file:recursos/splitflap7.png"),
            new Image("file:recursos/splitflap8.png"),
            new Image("file:recursos/splitflap9.png")  
        };
        
        letreiro1 = new ImageView[imagens.length];
        letreiro2 = new ImageView[imagens.length];
        letreiro3 = new ImageView[imagens.length];
        letreiro4 = new ImageView[imagens.length];
        
        // carregando as imagens na ImageView letreiro1 e 2.
        for (int i = imagens.length-1; i >= 0; i--) { 
            //letreiros do placar do Player 1
            letreiro1[i] = new ImageView(imagens[i]); //inserindo.
            letreiro1[i].setLayoutX(730); //posicionando.
            letreiro1[i].setLayoutY(127);
            letreiro1[i].setFitWidth(77); //redimensionando o tamanho.
            letreiro1[i].setFitHeight(99);
            letreiro1[i].setVisible(false); //deixa invisivel de imediato.
            
            letreiro2[i] = new ImageView(imagens[i]);
            letreiro2[i].setLayoutX(812);
            letreiro2[i].setLayoutY(127);
            letreiro2[i].setFitWidth(77);
            letreiro2[i].setFitHeight(99);
            letreiro2[i].setVisible(false);

            //letreiros do placar do Player 2
            letreiro3[i] = new ImageView(imagens[i]); //inserindo.
            letreiro3[i].setLayoutX(1094); //posicionando.
            letreiro3[i].setLayoutY(127);
            letreiro3[i].setFitWidth(77); //redimensionando o tamanho.
            letreiro3[i].setFitHeight(99);
            letreiro3[i].setVisible(false); //deixa invisivel de imediato.
            
            letreiro4[i] = new ImageView(imagens[i]);
            letreiro4[i].setLayoutX(1176);
            letreiro4[i].setLayoutY(127);
            letreiro4[i].setFitWidth(77);
            letreiro4[i].setFitHeight(99);
            letreiro4[i].setVisible(false);
            
        }
        
        //Criando os letreiro que ficará no centro com sinal "-".
        letreiro_central = new ImageView(new Image("file:recursos/splitflap-.png"));
        //posiciona.
        letreiro_central.setLayoutX(953);
        letreiro_central.setLayoutY(127);
        //redimensiona o tamanho.
        letreiro_central.setFitWidth(77);
        letreiro_central.setFitHeight(99);
        
        letreiro1[0].setVisible(true); //deixa a 1ª imagem do 1º segmento visível na interface grafica.
        letreiro2[0].setVisible(true); //deixa a 1ª imagem do 2º segmento visível na interface grafica.
        letreiro3[0].setVisible(true); //deixa a 1ª imagem do 3º segmento visível na interface grafica.
        letreiro4[0].setVisible(true); //deixa a 1ª imagem do 4º segmento visível na interface grafica.
        
        add = 0;
        
        // Atualiza os paineis Split-Flap de um jogador.
        onReelsFinished = () -> {
            System.out.println("[SISTEMA]: Atualizando placar com o resultado " + numeroPlacar +".");
            
            int d1 = numeroPlacar / 10; //extraindo digitos
            int d2 = numeroPlacar % 10;
            
            //Começa do número "letreiro1"
            //Vai até "d1"
            //incrementa em "add"
            // "true" é apenas para forcar a animação quando d1 e/ou d2 for igual a 0.
            //E no final, executa o que está no "Runnable aoFinalizar", que é a lambda abaixo.
            // Começa animação do letreiro 1
            Sounds.play("splitflap_rolling");
            if(statusRound){ //true == jogador 1
                for (int i = 0; i < imagens.length; i++) { letreiro1[i].setVisible(false);}//certifica que antes de atualizar o proximo numero algum numero anterior ainda esteja visivel (garbage collector).
                animarLetreiro(letreiro1, d1, add, true, CONST_SPEED_PLACAR, () -> {
                    // Quando letreiro 1 terminar, inicia letreiro 2
                    for (int i = 0; i < imagens.length; i++) { letreiro2[i].setVisible(false);} 
                    animarLetreiro(letreiro2, d2, add, true, CONST_SPEED_PLACAR, () -> {
                        // Quando terminar tudo
                        add = 0; // reinicia
                        Sounds.stop("splitflap_rolling");
                    });
                });
            } else{
                for (int i = 0; i < imagens.length; i++) { letreiro3[i].setVisible(false);}
                animarLetreiro(letreiro3, d1, add, true, CONST_SPEED_PLACAR, () -> {
                    for (int i = 0; i < imagens.length; i++) { letreiro4[i].setVisible(false);}
                    animarLetreiro(letreiro4, d2, add, true, CONST_SPEED_PLACAR, () -> {
                        add = 0;
                        Sounds.stop("splitflap_rolling");
                    });
                });
            }

        };


        eixoGiratorio_2 = new ImageView(new Image("file:recursos/eixo-giratorio-splitflap-2.png")); // eixo de background para os paineis Split-Flap.
        eixoGiratorio_2.setLayoutX(688);
        eixoGiratorio_2.setLayoutY(230);
        
        Image[] imagens2 = {
            new Image("file:recursos/splitflap-dolar-0.png"),
            new Image("file:recursos/splitflap-dolar-1.png"),
            new Image("file:recursos/splitflap-dolar-2.png"),
            new Image("file:recursos/splitflap-dolar-3.png"),
            new Image("file:recursos/splitflap-dolar-4.png"),
            new Image("file:recursos/splitflap-dolar-5.png"),
            new Image("file:recursos/splitflap-dolar-6.png"),
            new Image("file:recursos/splitflap-dolar-7.png"),
            new Image("file:recursos/splitflap-dolar-8.png"),
            new Image("file:recursos/splitflap-dolar-9.png"),
            new Image("file:recursos/splitflap-dolar-dolar.png"),
            new Image("file:recursos/splitflap-dolar-ponto.png")
        };
        
        letreiroAposta1 = new ImageView[imagens2.length];
        letreiroAposta2 = new ImageView[imagens2.length];
        letreiroAposta3 = new ImageView[imagens2.length];
        letreiroAposta4 = new ImageView[imagens2.length];
        letreiroAposta5 = new ImageView[imagens2.length];
        letreiroAposta6 = new ImageView[imagens2.length];
        letreiroAposta7 = new ImageView[imagens2.length];
        
        // carregando as imagens
        for (int i = imagens2.length-1; i >= 0; i--) { 
            letreiroAposta1[i] = new ImageView(imagens2[i]); //inserindo.
            letreiroAposta1[i].setLayoutX(720); //posicionando.
            letreiroAposta1[i].setLayoutY(240);
            letreiroAposta1[i].setFitWidth(72); //redimensionando o tamanho.
            letreiroAposta1[i].setFitHeight(94);
            letreiroAposta1[i].setVisible(false); //deixa invisivel de imediato.
            
            letreiroAposta2[i] = new ImageView(imagens2[i]);
            letreiroAposta2[i].setLayoutX(800);
            letreiroAposta2[i].setLayoutY(240);
            letreiroAposta2[i].setFitWidth(72);
            letreiroAposta2[i].setFitHeight(94);
            letreiroAposta2[i].setVisible(false);

            letreiroAposta3[i] = new ImageView(imagens2[i]); 
            letreiroAposta3[i].setLayoutX(880); 
            letreiroAposta3[i].setLayoutY(240);
            letreiroAposta3[i].setFitWidth(72); 
            letreiroAposta3[i].setFitHeight(94);
            letreiroAposta3[i].setVisible(false); 
            
            letreiroAposta4[i] = new ImageView(imagens2[i]);
            letreiroAposta4[i].setLayoutX(960);
            letreiroAposta4[i].setLayoutY(240);
            letreiroAposta4[i].setFitWidth(72);
            letreiroAposta4[i].setFitHeight(94);
            letreiroAposta4[i].setVisible(false);

            letreiroAposta5[i] = new ImageView(imagens2[i]);
            letreiroAposta5[i].setLayoutX(1040);
            letreiroAposta5[i].setLayoutY(240);
            letreiroAposta5[i].setFitWidth(72);
            letreiroAposta5[i].setFitHeight(94);
            letreiroAposta5[i].setVisible(false);

            letreiroAposta6[i] = new ImageView(imagens2[i]);
            letreiroAposta6[i].setLayoutX(1120);
            letreiroAposta6[i].setLayoutY(240);
            letreiroAposta6[i].setFitWidth(72);
            letreiroAposta6[i].setFitHeight(94);
            letreiroAposta6[i].setVisible(false);

            letreiroAposta7[i] = new ImageView(imagens2[i]);
            letreiroAposta7[i].setLayoutX(1200);
            letreiroAposta7[i].setLayoutY(240);
            letreiroAposta7[i].setFitWidth(72);
            letreiroAposta7[i].setFitHeight(94);
            letreiroAposta7[i].setVisible(false);
            
        }
        
        letreiroAposta1[11].setVisible(true); //mostra o "." inicialmente
        letreiroAposta2[11].setVisible(true); 
        letreiroAposta3[11].setVisible(true); 
        letreiroAposta4[11].setVisible(true);
        letreiroAposta5[11].setVisible(true); 
        letreiroAposta6[11].setVisible(true);  
        letreiroAposta7[11].setVisible(true);

        add = 0;
        // Atualiza os paineis Split-Flap da quantia apostada.
        onBetCompleted = () -> {  
            Sounds.play("splitflap_rolling");
            //chamada pra imprimir na interface:
            for (int i = 0; i < imagens2.length; i++) { letreiroAposta1[i].setVisible(false);}//certifica que antes de atualizar o proximo numero algum numero anterior ainda esteja visivel (garbage collector).
            animarLetreiro(letreiroAposta1, digitos[0], add, true, CONST_SPEED_APOSTA, () -> {
                for (int i = 0; i < imagens2.length; i++) { letreiroAposta2[i].setVisible(false);} 
                animarLetreiro(letreiroAposta2, digitos[1], add, true, CONST_SPEED_APOSTA, () -> {
                    for (int i = 0; i < imagens2.length; i++) { letreiroAposta3[i].setVisible(false);} 
                    animarLetreiro(letreiroAposta3, digitos[2], add, true, CONST_SPEED_APOSTA, () -> {
                        for (int i = 0; i < imagens2.length; i++) { letreiroAposta4[i].setVisible(false);} 
                        animarLetreiro(letreiroAposta4, digitos[3], add, true, CONST_SPEED_APOSTA, () -> {
                            for (int i = 0; i < imagens2.length; i++) { letreiroAposta5[i].setVisible(false);} 
                            animarLetreiro(letreiroAposta5, digitos[4], add, true, CONST_SPEED_APOSTA, () -> {
                                for (int i = 0; i < imagens2.length; i++) { letreiroAposta6[i].setVisible(false);} 
                                animarLetreiro(letreiroAposta6, digitos[5], add, true, CONST_SPEED_APOSTA, () -> {
                                    for (int i = 0; i < imagens2.length; i++) { letreiroAposta7[i].setVisible(false);} 
                                    animarLetreiro(letreiroAposta7, digitos[6], add, true, CONST_SPEED_APOSTA, () -> {
                                        add = 0; //reinicia
                                        Sounds.stop("splitflap_rolling"); //para os sons do split-flap
                                    });
                                });
                            });
                        });
                    });
                });
            });
        };


    }


    
    /**
     * Executa a animação de rotação de um painel Split-Flap até atingir o dígito/ícone desejado.
     * O método é recursivo e continua animando até que o valor final seja alcançado,
     * ocultando os frames anteriores e exibindo o atual.
     *
     * @param letreiro Array de {@link ImageView} contendo todas as imagens possíveis (ex: dígitos 0–9, ponto, cifrão, hífen, etc.).
     * @param alvo Valor final que o letreiro deve exibir (índice da imagem desejada).
     * @param atual Índice atual do letreiro no momento da chamada (posição visível).
     * @param forcar Se {@code true}, força a animação mesmo quando {@code atual == alvo}. Útil para a primeira execução ou quando se deseja reanimar a mesma posição.
     * @param speed_placar Velocidade da animação em segundos por frame (quanto menor, mais rápido).
     * @param aoFinalizar Ação a ser executada automaticamente quando o letreiro terminar de animar.
    */
    public void animarLetreiro(ImageView[] letreiro, int alvo, int atual, boolean forcar, double velocidade, Runnable aoFinalizar) {
        if (atual == alvo && !forcar) { //variavel forcar é unicamente para evitar erros quanto ao indice 0 na primeira execução. Nas chamadas subsequentes, ele será false.
            aoFinalizar.run();
            return;
        }

        int proximo = (atual + 1) % letreiro.length; //tecnica pra não estourar o indice maximo em letreiro.length.
    
        letreiro[atual].setVisible(true); //mostra a imagem atual.
        letreiro[proximo].setVisible(true); //mostra a proxima imagem pra na hora da animação não ficar com fundo vazio.

        // Roda a animação.
        RotateTransition rotacao = new RotateTransition(Duration.seconds(velocidade), letreiro[proximo]); // a duração da animação será de 200ms.
        rotacao.setFromAngle(180); // sai do angulo 0º.
        rotacao.setToAngle(0); // com destino ao angulo 180º.
        rotacao.setAxis(Rotate.X_AXIS); //rotaciona no eixo X.
        rotacao.setOnFinished(event -> { //evento pra ser executado automaticamente ao fim da execução da animação.
            letreiro[atual].setVisible(false); // 
            letreiro[atual].setRotate(0); // rotaciona de volta para a posição original.
            animarLetreiro(letreiro, alvo, proximo, false, velocidade, aoFinalizar); // próxima animação - chamada recursiva.
        });
        rotacao.play(); //executa a animação.
    }

    /**
     * 
     * @param id identificador da imagem no {@code letreiro1} (painel split-flap) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiro1}.
    */
    public ImageView getLetreiro1(int id){ return letreiro1[id];    }

    /**
     * 
     * @param id identificador da imagem no {@code letreiro2} (painel split-flap) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiro2}.
    */
    public ImageView getLetreiro2(int id){ return letreiro2[id];    }

    /**
     * 
     * @param id identificador da imagem no {@code letreiro3} (painel split-flap) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiro3}.
    */
    public ImageView getLetreiro3(int id){ return letreiro3[id];    }

    /**
     * 
     * @param id identificador da imagem no {@code letreiro4} (painel split-flap) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiro4}.
    */
    public ImageView getLetreiro4(int id){ return letreiro4[id];    }

    /**
     * 
     * 
     * @return {@link ImageView} do "-" do painel split-flap.
    */
    public ImageView getLetreiroCentral(){ return letreiro_central; }

    /**
     * 
     * 
     * @return {@link ImageView} que representa o eixo giratório onde os paineis split-flap dos jogadores estão inseridos.
    */
    public ImageView getEixoGiratorio()  { return eixoGiratorio;    }

    /**
     * 
     * 
     * @return {@link ImageView} que representa o eixo giratório onde os paineis split-flap da quantia apostada estão inseridos.
    */
    public ImageView getEixoGiratorio2()  { return eixoGiratorio_2; }

    /**
     * 
     * @param id identificador da imagem no {@code letreiroAposta1} (painel split-flap na cor verde) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiroAposta1}.
    */
    public ImageView getLetreiroAposta1(int id) {return letreiroAposta1[id];}

    /**
     * 
     * @param id identificador da imagem no {@code letreiroAposta2} (painel split-flap na cor verde) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiroAposta2}.
    */
    public ImageView getLetreiroAposta2(int id) {return letreiroAposta2[id];}

    /**
     * 
     * @param id identificador da imagem no {@code letreiroAposta3} (painel split-flap na cor verde) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiroAposta3}.
    */
    public ImageView getLetreiroAposta3(int id) {return letreiroAposta3[id];}

    /**
     * 
     * @param id identificador da imagem no {@code letreiroAposta4} (painel split-flap na cor verde) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiroAposta4}.
    */
    public ImageView getLetreiroAposta4(int id) {return letreiroAposta4[id];}

    /**
     * 
     * @param id identificador da imagem no {@code letreiroAposta5} (painel split-flap na cor verde) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiroAposta5}.
    */
    public ImageView getLetreiroAposta5(int id) {return letreiroAposta5[id];}

    /**
     * 
     * @param id identificador da imagem no {@code letreiroAposta6} (painel split-flap na cor verde) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiroAposta6}.
    */
    public ImageView getLetreiroAposta6(int id) {return letreiroAposta6[id];}

    /**
     * 
     * @param id identificador da imagem no {@code letreiroAposta7} (painel split-flap na cor verde) que contem imagens de (0-9) (.$)
     * @return {@link ImageView} de uma das imagens do {@code letreiroAposta7}.
    */
    public ImageView getLetreiroAposta7(int id) {return letreiroAposta7[id];}
    
    /**
     * Setter da variavel que contem o numero a ser mostrado no placar dos jogadores.
     * 
     * @param val valor da variável.
    */
    public void setNumeroPlacar(int val) { 
        this.numeroPlacar = val; 
    }

    /**
     * Setter da variavel que contem os digitos a serem impressos no painel split-flap de apostas.
     * 
     * @param digitos vetor de {@link int} com os números que serão mostrados nos paineis split-flap de aposta.
    */
    public void setDigitosPlacar(int[] digitos) { this.digitos = digitos; }

    /**
     * Getter da variavel com o valor maximo de digitos a serem impressos na tela.
     * 
     * @param 
    */
    public int getQtdLetreiros() { return qtdLetreiros; }

    /**
     * Setter da variavel que define qual jogador terá seu placar atualizado.
     * 
     * @param bool {@code true = jogador 1} | {@code false = jogador 2}
    */
    public void setStatusRound(boolean bool) { statusRound = bool; }
    
    
}
