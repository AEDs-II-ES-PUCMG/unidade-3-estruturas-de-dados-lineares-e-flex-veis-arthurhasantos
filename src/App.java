import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;

public class App {

	/** Nome do arquivo de dados. O arquivo deve estar localizado na raiz do projeto */
    static String nomeArquivoDados;

    /** Arquivo texto com pedidos ao encerrar a aplicação (raiz do projeto). */
    static final String NOME_ARQUIVO_PEDIDOS = "pedidos.txt";

    /**
     * Número de matrícula (apenas dígitos são considerados; cada dígito entra uma vez na ordem da string).
     * Substitua pelo seu número antes de enviar o trabalho.
     */
    private static final String NUMERO_MATRICULA = "764616";
    
    /** Scanner para leitura de dados do teclado */
    static Scanner teclado;

    /** Vetor de produtos cadastrados */
    static Produto[] produtosCadastrados;

    /** Quantidade de produtos cadastrados atualmente no vetor */
    static int quantosProdutos = 0;

    /** Pilha de pedidos */
    static Pilha<Pedido> pilhaPedidos = new Pilha<>();

    /** Pilha dos produtos mais recentemente incluídos em pedidos finalizados (topo = mais recente). */
    static Pilha<Produto> pilhaProdutosRecentes = new Pilha<>();
        
    static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /** Gera um efeito de pausa na CLI. Espera por um enter para continuar */
    static void pausa() {
        System.out.println("Digite enter para continuar...");
        teclado.nextLine();
    }

    /** Cabeçalho principal da CLI do sistema */
    static void cabecalho() {
        System.out.println("AEDs II COMÉRCIO DE COISINHAS");
        System.out.println("=============================");
    }
   
    static <T extends Number> T lerOpcao(String mensagem, Class<T> classe) {
        
    	T valor;
        
    	System.out.println(mensagem);
    	try {
            valor = classe.getConstructor(String.class).newInstance(teclado.nextLine());
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException 
        		| InvocationTargetException | NoSuchMethodException | SecurityException e) {
            return null;
        }
        return valor;
    }
    
    /** Imprime o menu principal, lê a opção do usuário e a retorna (int).
     * @return Um inteiro com a opção do usuário.
     */
    static int menu() {
        cabecalho();
        System.out.println("1 - Listar todos os produtos");
        System.out.println("2 - Procurar por um produto, por código");
        System.out.println("3 - Procurar por um produto, por nome");
        System.out.println("4 - Iniciar novo pedido");
        System.out.println("5 - Fechar pedido");
        System.out.println("6 - Listar produtos dos pedidos mais recentes");
        System.out.println("0 - Sair");
        System.out.print("Digite sua opção: ");
        return Integer.parseInt(teclado.nextLine());
    }
    
    /**
     * Lê os dados de um arquivo-texto e retorna um vetor de produtos. Arquivo-texto no formato
     * N  (quantidade de produtos) <br/>
     * tipo;descrição;preçoDeCusto;margemDeLucro;[dataDeValidade] <br/>
     * Deve haver uma linha para cada um dos produtos. Retorna um vetor vazio em caso de problemas com o arquivo.
     * @param nomeArquivoDados Nome do arquivo de dados a ser aberto.
     * @return Um vetor com os produtos carregados, ou vazio em caso de problemas de leitura.
     */
    static Produto[] lerProdutos(String nomeArquivoDados) {
    	
    	Scanner arquivo = null;
    	int numProdutos;
    	String linha;
    	Produto produto;
    	Produto[] produtosCadastrados;
    	
    	try {
    		arquivo = new Scanner(new File(nomeArquivoDados), Charset.forName("UTF-8"));
    		
    		numProdutos = Integer.parseInt(arquivo.nextLine());
    		produtosCadastrados = new Produto[numProdutos];
    		
    		for (int i = 0; i < numProdutos; i++) {
    			linha = arquivo.nextLine();
    			produto = Produto.criarDoTexto(linha);
    			produtosCadastrados[i] = produto;
    		}
    		quantosProdutos = numProdutos;
    		
    	} catch (IOException excecaoArquivo) {
    		produtosCadastrados = null;
    	} finally {
    		if (arquivo != null) {
    			arquivo.close();
    		}
    	}
    	
    	return produtosCadastrados;
    }
    
    /** Localiza um produto no vetor de produtos cadastrados, a partir do código de produto informado pelo usuário, e o retorna. 
     *  Em caso de não encontrar o produto, retorna null 
     */
    static Produto localizarProduto() {
        
    	Produto produto = null;
    	Boolean localizado = false;
    	
    	cabecalho();
    	System.out.println("Localizando um produto...");
        int idProduto = lerOpcao("Digite o código identificador do produto desejado: ", Integer.class);
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {
        	if (produtosCadastrados[i].hashCode() == idProduto) {
        		produto = produtosCadastrados[i];
        		localizado = true;
        	}
        }
        
        return produto;   
    }
    
    /** Localiza um produto no vetor de produtos cadastrados, a partir do nome de produto informado pelo usuário, e o retorna. 
     *  A busca não é sensível ao caso. Em caso de não encontrar o produto, retorna null
     *  @return O produto encontrado ou null, caso o produto não tenha sido localizado no vetor de produtos cadastrados.
     */
    static Produto localizarProdutoDescricao() {
        
    	Produto produto = null;
    	Boolean localizado = false;
    	String descricao;
    	
    	cabecalho();
    	System.out.println("Localizando um produto...");
    	System.out.println("Digite o nome ou a descrição do produto desejado:");
        descricao = teclado.nextLine();
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {
        	if (produtosCadastrados[i].descricao.equals(descricao)) {
        		produto = produtosCadastrados[i];
        		localizado = true;
    		}
        }
        
        return produto;
    }
    
    private static void mostrarProduto(Produto produto) {
    	
        cabecalho();
        String mensagem = "Dados inválidos para o produto!";
        
        if (produto != null){
            mensagem = String.format("Dados do produto:\n%s", produto);
        }
        
        System.out.println(mensagem);
    }
    
    /** Lista todos os produtos cadastrados, numerados, um por linha */
    static void listarTodosOsProdutos() {
    	
        cabecalho();
        System.out.println("\nPRODUTOS CADASTRADOS:");
        for (int i = 0; i < quantosProdutos; i++) {
        	System.out.println(String.format("%02d - %s", (i + 1), produtosCadastrados[i].toString()));
        }
    }
    
    /** 
     * Inicia um novo pedido.
     * Permite ao usuário escolher e incluir produtos no pedido.
     * @return O novo pedido
     */
    public static Pedido iniciarPedido() {
    	
    	int formaPagamento = lerOpcao("Digite a forma de pagamento do pedido, sendo 1 para pagamento à vista e 2 para pagamento a prazo", Integer.class);
    	Pedido pedido = new Pedido(LocalDate.now(), formaPagamento);
    	Produto produto;
    	int numProdutos;
    	
    	listarTodosOsProdutos();
    	System.out.println("Incluindo produtos no pedido...");
    	numProdutos = lerOpcao("Quantos produtos serão incluídos no pedido?", Integer.class);
        for (int i = 0; i < numProdutos; i++) {
        	produto = localizarProdutoDescricao();
        	if (produto == null) {
        		System.out.println("Produto não encontrado");
        		i--;
        	} else {
        		pedido.incluirProduto(produto);
        	}
        }
    	
    	return pedido;
    }
    
    /**
     * Finaliza um pedido (empilha o pedido, registra produtos na pilha dos mais recentes e libera o pedido em andamento).
     * @param pedido O pedido em andamento ou {@code null}
     * @return {@code null} após finalizar com sucesso; o mesmo {@code pedido} se não houver o que finalizar ou o pedido estiver vazio de itens.
     */
    public static Pedido finalizarPedido(Pedido pedido) {

    	if (pedido == null) {
    		System.out.println("Não há pedido em andamento para finalizar.");
    		return null;
    	}

    	if (pedido.getQuantosProdutos() == 0) {
    		System.out.println("O pedido não possui produtos. Inclua itens antes de finalizar.");
    		return pedido;
    	}

    	pilhaPedidos.empilhar(pedido);
    	Produto[] itens = pedido.getProdutos();
    	for (int i = 0; i < pedido.getQuantosProdutos(); i++) {
    		pilhaProdutosRecentes.empilhar(itens[i]);
    	}

    	System.out.println("Pedido finalizado e armazenado.");
    	System.out.println(pedido);
    	return null;
    }

    public static void listarProdutosPedidosRecentes() {

    	cabecalho();
    	if (pilhaProdutosRecentes.vazia()) {
    		System.out.println("Ainda não há produtos em pedidos finalizados.");
    		return;
    	}

    	Integer k = lerOpcao("Informe K (quantos produtos mais recentes deseja visualizar): ", Integer.class);
    	if (k == null || k <= 0) {
    		System.out.println("Valor inválido para K.");
    		return;
    	}

    	try {
    		Pilha<Produto> amostra = pilhaProdutosRecentes.subPilha(k);
    		System.out.println("Produtos nos K mais recentes (do mais novo para o mais antigo nesta lista):");
    		while (!amostra.vazia()) {
    			System.out.println(amostra.desempilhar());
    		}
    	} catch (IllegalArgumentException ex) {
    		System.out.println(ex.getMessage());
    	}
    }

    /** Imprime elementos do topo ao fundo sem alterar o estado final da pilha. */
    private static <E> void imprimirPilhaDoTopoAoFundo(Pilha<E> pilha) {

    	Pilha<E> auxiliar = new Pilha<>();
    	while (!pilha.vazia()) {
    		E item = pilha.desempilhar();
    		System.out.println(item);
    		auxiliar.empilhar(item);
    	}
    	while (!auxiliar.vazia()) {
    		pilha.empilhar(auxiliar.desempilhar());
    	}
    }

    /**
     * Tarefa 1: empilha dígitos distintos da matrícula, imprime e testa desempilhar.
     */
    static void executarTestePreliminarPilhaMatricula() {

    	System.out.println("--- Tarefa 1: teste da Pilha flexível com dígitos da matrícula ---");
    	Pilha<Integer> pilha = new Pilha<>();
    	String somenteDigitos = NUMERO_MATRICULA.replaceAll("\\D", "");
    	boolean[] digitosJaInseridos = new boolean[10];

    	for (int i = 0; i < somenteDigitos.length(); i++) {
    		char ch = somenteDigitos.charAt(i);
    		if (!Character.isDigit(ch)) {
    			continue;
    		}
    		int d = ch - '0';
    		if (!digitosJaInseridos[d]) {
    			digitosJaInseridos[d] = true;
    			pilha.empilhar(d);
    		}
    	}

    	if (pilha.vazia()) {
    		System.out.println("Nenhum dígito foi obtido da constante NUMERO_MATRICULA. Ajuste em App.java.");
    		return;
    	}

    	System.out.println("Conteúdo da pilha (do topo ao fundo), após empilhar os dígitos sem repetição:");
    	imprimirPilhaDoTopoAoFundo(pilha);

    	System.out.println("Teste de desempilhar até esvaziar:");
    	while (!pilha.vazia()) {
    		System.out.println("desempilhar() -> " + pilha.desempilhar());
    	}
    	System.out.println("--- Fim do teste preliminar da pilha ---\n");
    }

    /** Grava todos os pedidos da pilha em arquivo texto (formato próprio por linhas), preservando a pilha em memória. */
    static void gravarPedidosArquivo(String caminhoArquivo) {

    	List<Pedido> extracao = new ArrayList<>();
    	while (!pilhaPedidos.vazia()) {
    		extracao.add(pilhaPedidos.desempilhar());
    	}
    	Collections.reverse(extracao);

    	try (PrintWriter gravador = new PrintWriter(new File(caminhoArquivo), Charset.forName("UTF-8"))) {
    		gravador.println(extracao.size());
    		for (Pedido p : extracao) {
    			gravador.println(
    					String.join("|",
    							String.valueOf(p.getIdPedido()),
    							p.getDataPedido().toString(),
    							String.valueOf(p.getFormaDePagamento()),
    							String.valueOf(p.getQuantosProdutos())));
    			for (int i = 0; i < p.getQuantosProdutos(); i++) {
    				gravador.println(p.getProdutos()[i].gerarDadosTexto());
    			}
    		}
    	} catch (IOException e) {
    		System.err.println("Não foi possível gravar os pedidos: " + e.getMessage());
    	}

    	for (Pedido p : extracao) {
    		pilhaPedidos.empilhar(p);
    	}
    }
    
	public static void main(String[] args) {
		
		teclado = new Scanner(System.in, Charset.forName("UTF-8"));
        
		nomeArquivoDados = "produtos.txt";
        produtosCadastrados = lerProdutos(nomeArquivoDados);

        executarTestePreliminarPilhaMatricula();
        
        Pedido pedido = null;
        
        int opcao = -1;
      
        do{
            opcao = menu();
            switch (opcao) {
                case 1 -> listarTodosOsProdutos();
                case 2 -> mostrarProduto(localizarProduto());
                case 3 -> mostrarProduto(localizarProdutoDescricao());
                case 4 -> pedido = iniciarPedido();
                case 5 -> pedido = finalizarPedido(pedido);
                case 6 -> listarProdutosPedidosRecentes();
            }
            pausa();
        } while (opcao != 0);

        gravarPedidosArquivo(NOME_ARQUIVO_PEDIDOS);

        teclado.close();
    }
}
