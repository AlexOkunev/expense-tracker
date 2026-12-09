package com.expensetracker.common.cqrs;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CqrsBusTests {

    record Greet(String name) implements Command<String> {
    }

    record Shout(String text) implements Command<String> {
    }

    record Length(String text) implements Query<Integer> {
    }

    static class GreetHandler implements CommandHandler<Greet, String> {
        @Override
        public String handle(Greet command) {
            return "Привет, " + command.name();
        }
    }

    static class AnotherGreetHandler implements CommandHandler<Greet, String> {
        @Override
        public String handle(Greet command) {
            return "дубль";
        }
    }

    static class ShoutHandler implements CommandHandler<Shout, String> {
        @Override
        public String handle(Shout command) {
            return command.text().toUpperCase();
        }
    }

    static class LengthHandler implements QueryHandler<Length, Integer> {
        @Override
        public Integer handle(Length query) {
            return query.text().length();
        }
    }

    @Test
    void commandIsRoutedToHandlerByType() {
        CommandBus bus = new SpringCommandBus(List.of(new GreetHandler(), new ShoutHandler()));

        assertThat(bus.send(new Greet("Мир"))).isEqualTo("Привет, Мир");
        assertThat(bus.send(new Shout("abc"))).isEqualTo("ABC");
    }

    @Test
    void queryIsRoutedToHandlerByType() {
        QueryBus bus = new SpringQueryBus(List.of(new LengthHandler()));

        assertThat(bus.ask(new Length("abcd"))).isEqualTo(4);
    }

    @Test
    void duplicateHandlersFailOnStartup() {
        assertThatThrownBy(() -> new SpringCommandBus(List.of(new GreetHandler(), new AnotherGreetHandler())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining(Greet.class.getName());
    }

    @Test
    void missingHandlerFails() {
        CommandBus bus = new SpringCommandBus(List.of(new GreetHandler()));

        assertThatThrownBy(() -> bus.send(new Shout("x")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Не найден обработчик");
    }
}
