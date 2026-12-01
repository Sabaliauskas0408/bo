package controleBoletimOcorrencia;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/**
 * Janela (tela) para cadastrar um novo boletim de ocorrência.
 * Abre por cima do console e, ao clicar em "Cadastrar",
 * cria o objeto da categoria escolhida e manda para o gerenciador.
 */
public class TelaCadastroBoletim extends JDialog {

	private static final String SUBTRACAO = "Subtração Patrimonial";
	private static final String CONTRA_VIDA = "Crime contra a Vida";
	private static final String CIBERNETICO = "Crime Cibernético";
	private static final String TRANSITO = "Ocorrência de Trânsito";
	private static final String OUTROS = "Outros";

	private GerenciadorOcorrencias gerenciador;

	// ----- Campos comuns a todas as ocorrências -----
	private JTextField campoNumero = new JTextField(10);
	private JTextField campoData = new JTextField(10);
	private JTextField campoHora = new JTextField(10);
	private JTextField campoLocal = new JTextField(20);
	private JTextField campoDescricao = new JTextField(20);
	private JCheckBox caixaPossuiArma = new JCheckBox("Possui arma");
	private JTextField campoTipoArma = new JTextField(15);

	// ----- Categoria -----
	private JComboBox<String> comboCategoria = new JComboBox<>(
			new String[] { SUBTRACAO, CONTRA_VIDA, CIBERNETICO, TRANSITO, OUTROS });
	private JPanel painelEspecifico = new JPanel(new CardLayout());

	// Subtração Patrimonial
	private JTextField subTipo = new JTextField(15);
	private JTextField subBem = new JTextField(15);
	private JTextField subValor = new JTextField(10);

	// Crime contra a Vida
	private JTextField vidaTipo = new JTextField(15);
	private JTextField vidaVitimasFatais = new JTextField(5);

	// Crime Cibernético
	private JTextField cibTipo = new JTextField(15);
	private JTextField cibPlataforma = new JTextField(15);
	private JTextField cibPrejuizo = new JTextField(10);

	// Ocorrência de Trânsito
	private JTextField traTipo = new JTextField(15);
	private JCheckBox traMortes = new JCheckBox("Houve mortes");
	private JCheckBox traIncendio = new JCheckBox("Houve incêndio");
	private JTextField traVeiculos = new JTextField(5);
	private JTextField traFeridos = new JTextField(5);

	// Outros
	private JTextField outTipo = new JTextField(15);
	private JTextField outInfo = new JTextField(20);

	// ----- Pessoas envolvidas -----
	private ArrayList<Pessoa> vitimas = new ArrayList<>();
	private ArrayList<Pessoa> testemunhas = new ArrayList<>();
	private ArrayList<Pessoa> suspeitos = new ArrayList<>();

	public TelaCadastroBoletim(GerenciadorOcorrencias gerenciador) {
		super((java.awt.Frame) null, "SIGO - Cadastrar boletim", true);
		this.gerenciador = gerenciador;

		JPanel conteudo = new JPanel();
		conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
		conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		conteudo.add(criarPainelDadosGerais());
		conteudo.add(criarPainelCategoria());
		conteudo.add(criarPainelPessoa("Vítimas", vitimas));
		conteudo.add(criarPainelPessoa("Testemunhas", testemunhas));
		conteudo.add(criarPainelPessoa("Suspeitos", suspeitos));

		JButton botaoCadastrar = new JButton("Cadastrar");
		JButton botaoCancelar = new JButton("Cancelar");
		botaoCadastrar.addActionListener(e -> cadastrar());
		botaoCancelar.addActionListener(e -> dispose());

		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botoes.add(botaoCancelar);
		botoes.add(botaoCadastrar);

		setLayout(new BorderLayout());
		add(new JScrollPane(conteudo), BorderLayout.CENTER);
		add(botoes, BorderLayout.SOUTH);

		getRootPane().setDefaultButton(botaoCadastrar);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		pack();
		setSize(getWidth() + 30, Math.min(getHeight(), 750));
		setLocationRelativeTo(null);
	}

	/** Abre a tela e só retorna quando ela for fechada. */
	public static void abrir(GerenciadorOcorrencias gerenciador) {
		TelaCadastroBoletim tela = new TelaCadastroBoletim(gerenciador);
		tela.setAlwaysOnTop(true);
		tela.setVisible(true);
	}

	// ==================== Montagem da tela ====================

	private JPanel criarPainelDadosGerais() {
		JPanel painel = new JPanel(new GridLayout(0, 2, 5, 5));
		painel.setBorder(BorderFactory.createTitledBorder("Dados do boletim"));

		campoTipoArma.setEnabled(false);
		caixaPossuiArma.addActionListener(e -> campoTipoArma.setEnabled(caixaPossuiArma.isSelected()));

		painel.add(new JLabel("Número do BO:"));
		painel.add(campoNumero);
		painel.add(new JLabel("Data (dd/mm/aaaa):"));
		painel.add(campoData);
		painel.add(new JLabel("Hora (hh:mm):"));
		painel.add(campoHora);
		painel.add(new JLabel("Local:"));
		painel.add(campoLocal);
		painel.add(new JLabel("Descrição:"));
		painel.add(campoDescricao);
		painel.add(caixaPossuiArma);
		painel.add(new JLabel(""));
		painel.add(new JLabel("Tipo de arma:"));
		painel.add(campoTipoArma);
		return painel;
	}

	private JPanel criarPainelCategoria() {
		JPanel painel = new JPanel(new BorderLayout(5, 5));
		painel.setBorder(BorderFactory.createTitledBorder("Categoria"));

		painelEspecifico.add(montarGrade(
				"Tipo (ex: Furto, Roubo):", subTipo,
				"Bem subtraído:", subBem,
				"Valor estimado (R$):", subValor), SUBTRACAO);

		painelEspecifico.add(montarGrade(
				"Tipo:", vidaTipo,
				"Vítimas fatais:", vidaVitimasFatais), CONTRA_VIDA);

		painelEspecifico.add(montarGrade(
				"Tipo:", cibTipo,
				"Plataforma envolvida:", cibPlataforma,
				"Prejuízo (R$):", cibPrejuizo), CIBERNETICO);

		JPanel transito = montarGrade(
				"Tipo:", traTipo,
				"Quantidade de veículos:", traVeiculos,
				"Quantidade de feridos:", traFeridos);
		transito.add(traMortes);
		transito.add(traIncendio);
		painelEspecifico.add(transito, TRANSITO);

		painelEspecifico.add(montarGrade(
				"Tipo:", outTipo,
				"Informações adicionais:", outInfo), OUTROS);

		comboCategoria.addActionListener(e -> {
			CardLayout cartoes = (CardLayout) painelEspecifico.getLayout();
			cartoes.show(painelEspecifico, (String) comboCategoria.getSelectedItem());
		});

		painel.add(comboCategoria, BorderLayout.NORTH);
		painel.add(painelEspecifico, BorderLayout.CENTER);
		return painel;
	}

	/** Monta uma grade "rótulo | campo" a partir de pares (String, JTextField). */
	private JPanel montarGrade(Object... rotulosECampos) {
		JPanel grade = new JPanel(new GridLayout(0, 2, 5, 5));
		for (int i = 0; i < rotulosECampos.length; i += 2) {
			grade.add(new JLabel((String) rotulosECampos[i]));
			grade.add((JTextField) rotulosECampos[i + 1]);
		}
		return grade;
	}

	/** Painel com nome + contato + botão "Adicionar" e a lista das pessoas já adicionadas. */
	private JPanel criarPainelPessoa(String titulo, ArrayList<Pessoa> lista) {
		JPanel painel = new JPanel(new BorderLayout(5, 5));
		painel.setBorder(BorderFactory.createTitledBorder(titulo + " (opcional)"));

		JTextField campoNome = new JTextField(12);
		JTextField campoContato = new JTextField(10);
		JButton botaoAdicionar = new JButton("Adicionar");

		DefaultListModel<String> modelo = new DefaultListModel<>();
		JList<String> listaVisual = new JList<>(modelo);
		listaVisual.setVisibleRowCount(2);

		botaoAdicionar.addActionListener(e -> {
			String nome = campoNome.getText().trim();
			if (nome.isEmpty()) {
				mostrarErro("Informe o nome antes de adicionar.");
				return;
			}
			String contato = campoContato.getText().trim();
			lista.add(new Pessoa(nome, contato));
			modelo.addElement(nome + " - " + contato);
			campoNome.setText("");
			campoContato.setText("");
		});

		JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT));
		linha.add(new JLabel("Nome:"));
		linha.add(campoNome);
		linha.add(new JLabel("Contato:"));
		linha.add(campoContato);
		linha.add(botaoAdicionar);

		painel.add(linha, BorderLayout.NORTH);
		painel.add(new JScrollPane(listaVisual), BorderLayout.CENTER);
		return painel;
	}

	// ==================== Ação de cadastrar ====================

	private void cadastrar() {
		try {
			int numero = lerInteiro(campoNumero, "Número do BO");
			String data = lerTexto(campoData, "Data");
			String hora = lerTexto(campoHora, "Hora");
			String local = lerTexto(campoLocal, "Local");
			String descricao = lerTexto(campoDescricao, "Descrição");
			boolean possuiArma = caixaPossuiArma.isSelected();
			String tipoArma = possuiArma ? lerTexto(campoTipoArma, "Tipo de arma") : "";

			Ocorrencia ocorrencia;
			String categoria = (String) comboCategoria.getSelectedItem();

			switch (categoria) {
				case SUBTRACAO:
					ocorrencia = new SubtracaoPatrimonial(numero, data, hora, local, descricao,
							possuiArma, tipoArma,
							lerTexto(subTipo, "Tipo"),
							lerTexto(subBem, "Bem subtraído"),
							lerDecimal(subValor, "Valor estimado"));
					break;
				case CONTRA_VIDA:
					ocorrencia = new CrimeContraVida(numero, data, hora, local, descricao,
							possuiArma, tipoArma,
							lerTexto(vidaTipo, "Tipo"),
							lerInteiro(vidaVitimasFatais, "Vítimas fatais"));
					break;
				case CIBERNETICO:
					ocorrencia = new CrimeCibernetico(numero, data, hora, local, descricao,
							possuiArma, tipoArma,
							lerTexto(cibTipo, "Tipo"),
							lerTexto(cibPlataforma, "Plataforma envolvida"),
							lerDecimal(cibPrejuizo, "Prejuízo"));
					break;
				case TRANSITO:
					ocorrencia = new OcorrenciaTransito(numero, data, hora, local, descricao,
							possuiArma, tipoArma,
							lerTexto(traTipo, "Tipo"),
							traMortes.isSelected(),
							traIncendio.isSelected(),
							lerInteiro(traVeiculos, "Quantidade de veículos"),
							lerInteiro(traFeridos, "Quantidade de feridos"));
					break;
				default:
					ocorrencia = new Outros(numero, data, hora, local, descricao,
							possuiArma, tipoArma,
							lerTexto(outTipo, "Tipo"),
							lerTexto(outInfo, "Informações adicionais"));
			}

			for (Pessoa p : vitimas) {
				ocorrencia.adicionarVitima(p);
			}
			for (Pessoa p : testemunhas) {
				ocorrencia.adicionaTestemunha(p);
			}
			for (Pessoa p : suspeitos) {
				ocorrencia.adicionaSuspeito(p);
			}

			if (gerenciador.cadastrar(ocorrencia)) {
				JOptionPane.showMessageDialog(this,
						"Boletim nº " + numero + " cadastrado com sucesso!",
						"Cadastro realizado", JOptionPane.INFORMATION_MESSAGE);
				System.out.println("Boletim nº " + numero + " cadastrado pela tela.");
				dispose();
			} else {
				mostrarErro("Já existe um boletim com o número " + numero + ".");
			}

		} catch (IllegalArgumentException erro) {
			mostrarErro(erro.getMessage());
		}
	}

	// ==================== Leitura e validação dos campos ====================

	private String lerTexto(JTextField campo, String nomeCampo) {
		String texto = campo.getText().trim();
		if (texto.isEmpty()) {
			campo.requestFocus();
			throw new IllegalArgumentException("Preencha o campo \"" + nomeCampo + "\".");
		}
		return texto;
	}

	private int lerInteiro(JTextField campo, String nomeCampo) {
		String texto = lerTexto(campo, nomeCampo);
		try {
			return Integer.parseInt(texto);
		} catch (NumberFormatException e) {
			campo.requestFocus();
			throw new IllegalArgumentException("O campo \"" + nomeCampo + "\" deve ser um número inteiro.");
		}
	}

	private double lerDecimal(JTextField campo, String nomeCampo) {
		String texto = lerTexto(campo, nomeCampo).replace(",", ".");
		try {
			return Double.parseDouble(texto);
		} catch (NumberFormatException e) {
			campo.requestFocus();
			throw new IllegalArgumentException("O campo \"" + nomeCampo + "\" deve ser um número (ex: 1500,00).");
		}
	}

	private void mostrarErro(String mensagem) {
		JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
	}
}
