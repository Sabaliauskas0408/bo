package controleBoletimOcorrencia;

import java.util.Scanner;

public class Programa {

	public static void main(String[] args) {
		
		Scanner entrada = new Scanner(System.in);

        GerenciadorOcorrencias gerenciador =
                new GerenciadorOcorrencias();
        
        cadastrarDadosIniciais(gerenciador);
        int opcao;

        do {
            System.out.println("\n====================================");
            System.out.println(" SIGO - GESTÃO DE OCORRÊNCIAS");
            System.out.println("====================================");
            System.out.println("1 - Cadastrar boletim");
            System.out.println("2 - Buscar boletim");
            System.out.println("3 - Alterar boletim");
            System.out.println("4 - Excluir boletim");
            System.out.println("5 - Listar boletins");
            System.out.println("6 - Listar boletins ordenados");
            System.out.println("7 - Visualizar histórico");
            System.out.println("0 - Sair");
            System.out.println("====================================");
            System.out.print("Escolha uma opção: ");

            opcao = entrada.nextInt();

            switch (opcao) {

                case 1:
                    // Pede os dados do novo boletim pelo terminal e cadastra
                    cadastrarBoletim(entrada, gerenciador);
                    break;

                case 2:
                    System.out.print("Número do BO: ");
                    int numeroBusca = entrada.nextInt();

                    Ocorrencia encontrada =
                            gerenciador.buscarPorNumero(numeroBusca);

                    if (encontrada != null) {
                        System.out.println(
                            encontrada.gerarRelatorio()
                        );
                    } else {
                        System.out.println("Boletim não encontrado.");
                    }
                    break;

                case 3:
                    System.out.print("Número do BO: ");
                    int numeroAlteracao = entrada.nextInt();

                    System.out.println("1 - Alterar status");
                    System.out.println("2 - Alterar descrição");
                    System.out.print("Escolha: ");
                    int tipoAlteracao = entrada.nextInt();

                    entrada.nextLine();

                    boolean alterado = false;

                    if (tipoAlteracao == 1) {
                        System.out.print("Novo status: ");
                        String novoStatus = entrada.nextLine();

                        alterado = gerenciador.alterarStatus(
                                numeroAlteracao, novoStatus
                        );

                    } else if (tipoAlteracao == 2) {
                        System.out.print("Nova descrição: ");
                        String novaDescricao = entrada.nextLine();

                        alterado = gerenciador.alterarDescricao(
                                numeroAlteracao, novaDescricao
                        );
                    }

                    if (alterado) {
                        System.out.println("Boletim atualizado!");
                    } else {
                        System.out.println(
                            "Alteração não realizada."
                        );
                    }
                    break;

                case 4:
                    System.out.print("Número do BO: ");
                    int numeroExclusao = entrada.nextInt();

                    if (gerenciador.remover(numeroExclusao)) {
                        System.out.println("Boletim excluído!");
                    } else {
                        System.out.println(
                            "Boletim não encontrado."
                        );
                    }
                    break;

                case 5:
                    gerenciador.listarEmTabela();
                    break;

                case 6:
                    gerenciador.ordenarPorNumero();
                    break;

                case 7:
                    System.out.print("Número do BO: ");
                    int numeroHistorico = entrada.nextInt();

                    Ocorrencia boletimHistorico =
                            gerenciador.buscarPorNumero(numeroHistorico);

                    if (boletimHistorico != null) {
                        System.out.println("--- HISTÓRICO DO BO Nº "
                                + numeroHistorico + " ---");
                        // Mostra todos os registros guardados na classe Historico
                        boletimHistorico.exibirHistorico();
                    } else {
                        System.out.println("Boletim não encontrado.");
                    }
                    break;

                case 0:
                    System.out.println("Encerrando o SIGO...");
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 0);

        entrada.close();

	}


/**
 * Cadastra um novo boletim pedindo os dados ao usuário pelo terminal.
 * Primeiro lê os dados comuns a toda ocorrência, depois a categoria
 * e os dados específicos dela, e por fim as pessoas envolvidas.
 */
public static void cadastrarBoletim(Scanner entrada,
        GerenciadorOcorrencias gerenciador) {

    System.out.println("\n------- CADASTRAR BOLETIM -------");

    System.out.print("Número do BO: ");
    int numero = entrada.nextInt();
    entrada.nextLine(); // limpa o "Enter" que sobrou do nextInt

    // Não deixa cadastrar dois boletins com o mesmo número
    if (gerenciador.buscarPorNumero(numero) != null) {
        System.out.println("Já existe um boletim com esse número.");
        return;
    }

    // ----- Dados comuns (classe Ocorrencia) -----
    System.out.print("Data (dd/mm/aaaa): ");
    String data = entrada.nextLine();

    System.out.print("Hora (hh:mm): ");
    String hora = entrada.nextLine();

    System.out.print("Local: ");
    String local = entrada.nextLine();

    System.out.print("Descrição: ");
    String descricao = entrada.nextLine();

    System.out.print("Possui arma? (S/N): ");
    boolean possuiArma = entrada.nextLine().equalsIgnoreCase("S");

    String tipoArma = "";
    if (possuiArma) {
        System.out.print("Tipo de arma: ");
        tipoArma = entrada.nextLine();
    }

    // ----- Categoria (qual subclasse de Ocorrencia será criada) -----
    System.out.println("Categoria:");
    System.out.println("1 - Subtração Patrimonial");
    System.out.println("2 - Crime contra a Vida");
    System.out.println("3 - Crime Cibernético");
    System.out.println("4 - Ocorrência de Trânsito");
    System.out.println("5 - Outros");
    System.out.print("Escolha: ");
    int categoria = entrada.nextInt();
    entrada.nextLine();

    // Variável do tipo da classe abstrata: recebe o objeto
    // da subclasse escolhida (polimorfismo)
    Ocorrencia novaOcorrencia;

    switch (categoria) {

        case 1:
            System.out.print("Tipo (ex: Furto, Roubo): ");
            String tipoSubtracao = entrada.nextLine();
            System.out.print("Bem subtraído: ");
            String bemSubtraido = entrada.nextLine();
            System.out.print("Valor estimado (R$): ");
            double valorEstimado = entrada.nextDouble();
            entrada.nextLine();

            novaOcorrencia = new SubtracaoPatrimonial(numero, data, hora,
                    local, descricao, possuiArma, tipoArma,
                    tipoSubtracao, bemSubtraido, valorEstimado);
            break;

        case 2:
            System.out.print("Tipo (ex: Homicídio): ");
            String tipoContraVida = entrada.nextLine();
            System.out.print("Quantidade de vítimas fatais: ");
            int vitimasFatais = entrada.nextInt();
            entrada.nextLine();

            novaOcorrencia = new CrimeContraVida(numero, data, hora,
                    local, descricao, possuiArma, tipoArma,
                    tipoContraVida, vitimasFatais);
            break;

        case 3:
            System.out.print("Tipo (ex: Fraude digital): ");
            String tipoCibernetico = entrada.nextLine();
            System.out.print("Plataforma envolvida: ");
            String plataforma = entrada.nextLine();
            System.out.print("Prejuízo (R$): ");
            double prejuizo = entrada.nextDouble();
            entrada.nextLine();

            novaOcorrencia = new CrimeCibernetico(numero, data, hora,
                    local, descricao, possuiArma, tipoArma,
                    tipoCibernetico, plataforma, prejuizo);
            break;

        case 4:
            System.out.print("Tipo (ex: Colisão): ");
            String tipoTransito = entrada.nextLine();
            System.out.print("Houve mortes? (S/N): ");
            boolean houveMortes = entrada.nextLine().equalsIgnoreCase("S");
            System.out.print("Houve incêndio? (S/N): ");
            boolean houveIncendio = entrada.nextLine().equalsIgnoreCase("S");
            System.out.print("Quantidade de veículos: ");
            int quantidadeVeiculos = entrada.nextInt();
            System.out.print("Quantidade de feridos: ");
            int quantidadeFeridos = entrada.nextInt();
            entrada.nextLine();

            novaOcorrencia = new OcorrenciaTransito(numero, data, hora,
                    local, descricao, possuiArma, tipoArma,
                    tipoTransito, houveMortes, houveIncendio,
                    quantidadeVeiculos, quantidadeFeridos);
            break;

        case 5:
            System.out.print("Tipo: ");
            String tipoOutros = entrada.nextLine();
            System.out.print("Informações adicionais: ");
            String informacoes = entrada.nextLine();

            novaOcorrencia = new Outros(numero, data, hora,
                    local, descricao, possuiArma, tipoArma,
                    tipoOutros, informacoes);
            break;

        default:
            System.out.println("Categoria inválida! Cadastro cancelado.");
            return;
    }

    // ----- Pessoas envolvidas (composição: a ocorrência guarda as pessoas) -----
    System.out.print("Quantas vítimas deseja adicionar? ");
    int quantidadeVitimas = entrada.nextInt();
    entrada.nextLine();
    for (int i = 1; i <= quantidadeVitimas; i++) {
        novaOcorrencia.adicionarVitima(lerPessoa(entrada, "Vítima " + i));
    }

    System.out.print("Quantas testemunhas deseja adicionar? ");
    int quantidadeTestemunhas = entrada.nextInt();
    entrada.nextLine();
    for (int i = 1; i <= quantidadeTestemunhas; i++) {
        novaOcorrencia.adicionaTestemunha(lerPessoa(entrada, "Testemunha " + i));
    }

    System.out.print("Quantos suspeitos deseja adicionar? ");
    int quantidadeSuspeitos = entrada.nextInt();
    entrada.nextLine();
    for (int i = 1; i <= quantidadeSuspeitos; i++) {
        novaOcorrencia.adicionaSuspeito(lerPessoa(entrada, "Suspeito " + i));
    }

    // Guarda o boletim no ArrayList do gerenciador
    if (gerenciador.cadastrar(novaOcorrencia)) {
        System.out.println("Boletim cadastrado com sucesso!");
    } else {
        System.out.println("Não foi possível cadastrar o boletim.");
    }
}

/**
 * Lê o nome e o contato de uma pessoa pelo terminal
 * e devolve um objeto Pessoa com esses dados.
 */
public static Pessoa lerPessoa(Scanner entrada, String titulo) {

    System.out.print(titulo + " - nome: ");
    String nome = entrada.nextLine();

    System.out.print(titulo + " - contato: ");
    String contato = entrada.nextLine();

    return new Pessoa(nome, contato);
}

public static void cadastrarDadosIniciais(
        GerenciadorOcorrencias gerenciador) {

    for (int i = 1; i <= 7; i++) {

        SubtracaoPatrimonial subtracao =
                new SubtracaoPatrimonial(
                    1000 + i,
                    "20/11/2026",
                    "10:00",
                    "Salvador - BA",
                    "Subtração de objeto pessoal",
                    false,
                    "",
                    "Furto",
                    "Celular",
                    1000.00 + i * 100
                );

        gerenciador.cadastrar(subtracao);

        CrimeContraVida contraVida =
                new CrimeContraVida(
                    2000 + i,
                    "20/11/2026",
                    "11:00",
                    "Salvador - BA",
                    "Tentativa de homicídio",
                    true,
                    "Arma de fogo",
                    "Tentativa de homicídio",
                    0
                );

        gerenciador.cadastrar(contraVida);

        CrimeCibernetico cibernetico =
                new CrimeCibernetico(
                    3000 + i,
                    "21/11/2026",
                    "14:00",
                    "Salvador - BA",
                    "Fraude realizada pela internet",
                    false,
                    "",
                    "Fraude digital",
                    "WhatsApp",
                    500.00 + i * 200
                );

        gerenciador.cadastrar(cibernetico);

        OcorrenciaTransito transito =
                new OcorrenciaTransito(
                    4000 + i,
                    "22/11/2026",
                    "18:00",
                    "Av. Paralela, Salvador - BA",
                    "Colisão entre veículos",
                    false,
                    "",
                    "Colisão",
                    false,
                    false,
                    2,
                    1
                );

        gerenciador.cadastrar(transito);

        Outros outros =
                new Outros(
                    5000 + i,
                    "23/11/2026",
                    "22:00",
                    "Salvador - BA",
                    "Perturbação do sossego",
                    false,
                    "",
                    "Perturbação do sossego",
                    "Som alto em residência vizinha"
                );

        gerenciador.cadastrar(outros);

        Pessoa vitima = new Pessoa(
                "Vitima " + i,
                "7199999000" + i
        );

        Pessoa testemunha = new Pessoa(
                "Testemunha " + i,
                "7188888000" + i
        );

        subtracao.adicionarVitima(vitima);
        contraVida.adicionarVitima(vitima);
        cibernetico.adicionarVitima(vitima);
        transito.adicionarVitima(vitima);
        outros.adicionarVitima(vitima);

        subtracao.adicionaTestemunha(testemunha);
        transito.adicionaTestemunha(testemunha);
    }

    System.out.println("Dados iniciais cadastrados!");
    
	}

}
