package com.cofrinho.banco.support;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.datasource.DelegatingDataSource;

import javax.sql.DataSource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Executa duas requisições ao mesmo tempo e alinha o acesso delas ao banco, para que o resultado
 * não dependa de sorte. Toda espera tem tempo máximo.
 */
public final class SimultaneousRequests {

    private static final ThreadLocal<Participant> CURRENT = new ThreadLocal<>();

    private SimultaneousRequests() {
    }

    public static <T> List<T> run(Callable<T> first, Callable<T> second) {
        Meeting meeting = new Meeting(new CountDownLatch(2), new CountDownLatch(2), new CountDownLatch(2));
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<T> one = executor.submit(participating(meeting, first));
            Future<T> other = executor.submit(participating(meeting, second));
            return List.of(one.get(30, TimeUnit.SECONDS), other.get(30, TimeUnit.SECONDS));
        } catch (Exception e) {
            throw new AssertionError("As requisições simultâneas não terminaram a tempo", e);
        } finally {
            executor.shutdownNow();
        }
    }

    private static <T> Callable<T> participating(Meeting meeting, Callable<T> request) {
        return () -> {
            CURRENT.set(new Participant(meeting));
            try {
                return request.call();
            } finally {
                CURRENT.remove();
            }
        };
    }

    private record Meeting(CountDownLatch beforeBalanceWrite, CountDownLatch afterAccountAccess,
                           CountDownLatch beforeCommit) {
    }

    private static final class Participant {

        private final Meeting meeting;
        private final Set<CountDownLatch> visited = new HashSet<>();
        private boolean wrote;

        private Participant(Meeting meeting) {
            this.meeting = meeting;
        }

        private void arrive(CountDownLatch point) throws InterruptedException {
            if (visited.add(point)) {
                point.countDown();
                point.await(1, TimeUnit.SECONDS);
            }
        }
    }

    @TestConfiguration(proxyBeanMethods = false)
    public static class Instrumentation {

        @Bean
        static BeanPostProcessor instrumentedDataSource() {
            return new BeanPostProcessor() {
                @Override
                public Object postProcessAfterInitialization(Object bean, String beanName) {
                    if (!(bean instanceof DataSource dataSource)) {
                        return bean;
                    }
                    return new DelegatingDataSource(dataSource) {
                        @Override
                        public Connection getConnection() throws SQLException {
                            return instrument(super.getConnection());
                        }
                    };
                }
            };
        }

        private static Connection instrument(Connection connection) {
            return proxy(Connection.class, (self, method, args) -> {
                Participant participant = CURRENT.get();
                if (participant != null && method.getName().equals("commit") && participant.wrote) {
                    participant.arrive(participant.meeting.beforeCommit());
                }
                Object result = call(connection, method, args);
                if (result instanceof PreparedStatement statement && method.getName().equals("prepareStatement")) {
                    return instrument(statement, ((String) args[0]).strip().toLowerCase(Locale.ROOT));
                }
                return result;
            });
        }

        private static PreparedStatement instrument(PreparedStatement statement, String sql) {
            return proxy(PreparedStatement.class, (self, method, args) -> {
                Participant participant = CURRENT.get();
                if (participant == null || !method.getName().startsWith("execute")) {
                    return call(statement, method, args);
                }
                boolean balanceWrite = sql.startsWith("update accounts");
                if (balanceWrite) {
                    participant.arrive(participant.meeting.beforeBalanceWrite());
                }
                Object result = call(statement, method, args);
                participant.wrote |= !sql.startsWith("select");
                if (balanceWrite || sql.startsWith("select") && sql.contains("from accounts ")) {
                    participant.arrive(participant.meeting.afterAccountAccess());
                }
                return result;
            });
        }

        private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
            return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
        }

        private static Object call(Object target, Method method, Object[] args) throws Throwable {
            try {
                return method.invoke(target, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }
}
