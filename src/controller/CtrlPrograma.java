package controller;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import controller.agencia.CtrlManterAgencias;
import controller.conta.CtrlManterContas;
import model.dao.Serializador;
import viewer.JanelaPrincipal;

public class CtrlPrograma extends CtrlAbstrato {
	//
	// ATRIBUTOS
	//
	private JanelaPrincipal    janela; 
	private CtrlManterAgencias ctrlConsultarAgencias;
	private CtrlManterContas   ctrlConsultarContas;
	
	//
	// MÉTODOS
	//
	public CtrlPrograma() {
		// Chamada ao construtor de CtrlAbstrato. Como o CtrlPrograma é o
		// único que não tem um CtrlPai, passamos 'null' como parâmetro
		super(null);
		// Recuperando os objetos da Serialização
		Serializador.recuperarObjetos();		
		// Carregando todos os controladores de caso de uso
		this.carregarControladores();		
		// Instanciando a JanelaPrincipal
		this.janela = new JanelaPrincipal(this);
		// Estamos mandando a mensagem 'setVisible(true)' para
		// o objeto apontado por 'janela'
		this.janela.setVisible(true);
	}
	
	public static String obterNomeCasoDeUso() {
		return "Controlador do Programa";
	}

	public void carregarControladores() {
		// Recuperando todas as classes presentes dentro do pacote "controller"
		List<String> classesDeControle = this.obterClassesNoPacote("controller");
		// Para cada classe descoberta no pacote "controller"
		for(String nomeClasse : classesDeControle) {
			try {
				// Carregando o bytecode de cada controlador
				Class classeCtrl = Class.forName(nomeClasse);
				// Se a classe tem em sua declaração o modificador "abstract" 
				// (ou seja, se a classe é abstrata, não faremos nada)
				if(Modifier.isAbstract(classeCtrl.getModifiers()))
					continue;					
				// Recuperando o método "obterNomeCasoDeUso"
				Method metodoNomeCasoDeUso = classeCtrl.getMethod("obterNomeCasoDeUso");
				// Como o método é estático, não precisamos passar um objeto no invoke				
				String nome = (String)metodoNomeCasoDeUso.invoke(null);				
				// Exibo o nome do caso de uso na console
				System.out.println(nome);				
			} catch (ClassNotFoundException | NoSuchMethodException | 
					 InvocationTargetException | IllegalAccessException e) {
				e.printStackTrace();
			}
		}
	}
	
	/**
	 * Retorna o bem tanível associado ao caso de uso
	 */
	public Object getBemTangivel() {
		// Como é o CtrlPrograma, não temos um bem tangível para retornar
		return null;
	}
	
	/**
	 * Define o que deve ser feito ao encerrar o controlador
	 */
	public void encerrar() {
		// Notifico ao cliente que o sistema será encerrado
		this.janela.notificar("Encerrando a execução do sistema");
		// Fecho a janela principal
		this.janela.setVisible(false);
		// Solicito a persistência dos objetos 
		Serializador.salvarObjetos();
		// Encerro o programa
		System.exit(0);
	}
	
	/* *********************************************************** */

	/**
	 * Iniciando a execução do caso de uso 'Consultar Agencias'
	 */
	public void iniciarConsultarAgencias() {
		this.ctrlConsultarAgencias = new CtrlManterAgencias(this);
	}
	
	/**
	 * Método que será executado quando o caso de uso 'Consultar Agencias'
	 * for finalizado
	 */
	public void fimConsultarAgencias() {
		this.ctrlConsultarAgencias = null;
	}
	
	/* *********************************************************** */

	/**
	 * Iniciando a execução do caso de uso 'Consultar Contas'
	 */
	public void iniciarConsultarContas() {
		this.ctrlConsultarContas = new CtrlManterContas(this);
	}
	
	/**
	 * Método que será executado quando o caso de uso 'Consultar Contas'
	 * for finalizado
	 */
	public void fimConsultarContas() {
		this.ctrlConsultarContas = null;
	}
	
	/** 
	 * Retorna uma lista de String com o nome completo de todas as
	 * classes presentes em um determinado pacote
	 * @param nomePacote
	 * @return
	 */
	public List<String> obterClassesNoPacote(String nomePacote) {
		// Crio uma lista para armazenar as classes do pacote
		List<String> classes = new ArrayList<>();
		try {
			// Troco '.' por '/' no nome do pacote para poder me referir a uma pasta
			String pathPacote = nomePacote.replace('.', '/');
			// Obtenho o Class Loader da JVM em execução
			ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
			// Recupero a URL associada à pasta do pacote
			URL urlPacote = classLoader.getResource(pathPacote);
			// Se o pacote não foi encontrado, retornamos a lista vazia
			if (urlPacote == null) {
				System.err.println("Pacote não encontrado: " + nomePacote);
				return classes;
			}
			// Recupero a pasta do pacote
			File diretorioDoPacote = new File(urlPacote.getFile());
			this.analisarDiretorio(diretorioDoPacote, nomePacote, classes);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return classes;
	}

	private void analisarDiretorio(File diretorio, String nomePacote, List<String> classes) {
		// Se o File não é um diretório, saio do método
		if (!diretorio.exists() || !diretorio.isDirectory())
			return;
		// Recupero os objetos File associados ao diretório
		File[] arquivos = diretorio.listFiles();
		if (arquivos == null)
			return;
		// Para cada arquivo
		for (File file : arquivos) {
			// Se o arquivo corresponde a um diretório
			if (file.isDirectory()) {
				analisarDiretorio(file, nomePacote + "." + file.getName(), classes);
			} 
			// Se o nome do arquivo termina com ".class" então representa uma classe
			else if (file.getName().endsWith(".class")) {
				String nomeArq = file.getName();
				// Retirando o ".class" do final do nome do arquivo
				String nomeArquivoSemExtensao = nomeArq.substring(0, nomeArq.length() - 6);
				String nomeClasse = nomePacote + "." + nomeArquivoSemExtensao;
				// Adicionando o nome à lista a ser retornada
				classes.add(nomeClasse);
			}
		}
	}

	/**
	 * Método main
	 */
	public static void main(String[] args) {
		new CtrlPrograma();
	}
}
