package br.com.barbertime.service;

import br.com.barbertime.model.Agendamento;
import br.com.barbertime.model.Barbeiro;
import br.com.barbertime.model.Cliente;
import br.com.barbertime.model.Servico;
import br.com.barbertime.model.StatusAgendamento;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Gerencia agendamentos em memoria e impede horarios sobrepostos
 * para o mesmo barbeiro. Os dados ainda nao sao salvos em banco.
 */
public class AgendamentoService {
    private final List<Agendamento> agendamentos = new ArrayList<>();
    private long proximoId = 1L;

    /** Cria um agendamento se os dados e o horario forem validos. */
    public Agendamento criar(Cliente cliente, Barbeiro barbeiro,
                             Servico servico, LocalDateTime inicio) {
        Objects.requireNonNull(cliente, "Cliente obrigatorio");
        Objects.requireNonNull(barbeiro, "Barbeiro obrigatorio");
        Objects.requireNonNull(servico, "Servico obrigatorio");
        Objects.requireNonNull(inicio, "Data e hora obrigatorias");

        if (barbeiro.getId() == null) {
            throw new IllegalArgumentException("O barbeiro precisa de um ID");
        }
        if (servico.getDuracaoMinutos() <= 0) {
            throw new IllegalArgumentException("A duracao do servico deve ser positiva");
        }
        if (inicio.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Nao e possivel agendar no passado");
        }
        if (temConflito(barbeiro, inicio, servico.getDuracaoMinutos())) {
            throw new IllegalArgumentException("Horario indisponivel para este barbeiro");
        }

        Agendamento agendamento = new Agendamento(
                proximoId++, inicio, StatusAgendamento.AGENDADO,
                cliente, barbeiro, servico
        );
        agendamentos.add(agendamento);
        return agendamento;
    }

    /** Verifica a sobreposicao, considerando a duracao de cada servico. */
    public boolean temConflito(Barbeiro barbeiro, LocalDateTime inicio,
                               int duracaoMinutos) {
        Objects.requireNonNull(barbeiro, "Barbeiro obrigatorio");
        Objects.requireNonNull(inicio, "Data e hora obrigatorias");
        if (barbeiro.getId() == null || duracaoMinutos <= 0) {
            throw new IllegalArgumentException("Informe um barbeiro com ID e uma duracao positiva");
        }

        LocalDateTime fim = inicio.plusMinutes(duracaoMinutos);
        for (Agendamento existente : agendamentos) {
            if (existente.getStatus() == StatusAgendamento.CANCELADO) {
                continue;
            }
            if (!Objects.equals(existente.getBarbeiro().getId(), barbeiro.getId())) {
                continue;
            }

            LocalDateTime inicioExistente = existente.getDataHora();
            LocalDateTime fimExistente = inicioExistente.plusMinutes(
                    existente.getServico().getDuracaoMinutos()
            );

            if (inicio.isBefore(fimExistente) && inicioExistente.isBefore(fim)) {
                return true;
            }
        }
        return false;
    }

    /** Cancela uma reserva ativa e libera o horario correspondente. */
    public boolean cancelar(long id) {
        for (Agendamento agendamento : agendamentos) {
            if (agendamento.getId() != null && agendamento.getId() == id) {
                if (agendamento.getStatus() == StatusAgendamento.CANCELADO ||
                        agendamento.getStatus() == StatusAgendamento.CONCLUIDO) {
                    return false;
                }
                agendamento.setStatus(StatusAgendamento.CANCELADO);
                return true;
            }
        }
        return false;
    }

    /** Devolve uma copia imutavel da lista atual de agendamentos. */
    public List<Agendamento> listar() {
        return List.copyOf(agendamentos);
    }

    /** Recupera registros salvos e ajusta a numeracao para evitar IDs repetidos. */
    public void restaurar(List<Agendamento> registros) {
        Objects.requireNonNull(registros, "Registros obrigatorios");
        long maiorId = 0;
        java.util.Set<Long> ids = new java.util.HashSet<>();
        for (Agendamento a : registros) {
            if (a == null || a.getId() == null || a.getId() < 1 ||
                    a.getCliente() == null || a.getBarbeiro() == null ||
                    a.getServico() == null || a.getDataHora() == null || a.getStatus() == null ||
                    !ids.add(a.getId())) {
                throw new IllegalArgumentException("Registros salvos invalidos ou com IDs repetidos");
            }
            maiorId = Math.max(maiorId, a.getId());
        }
        agendamentos.clear();
        agendamentos.addAll(registros);
        proximoId = maiorId + 1;
    }

}