package it.pagopa.ecommerce.commons.client;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import reactor.netty.http.client.HttpClient;

import java.util.concurrent.TimeUnit;

/**
 * Creates opt-in Reactor Netty connectors for Spring WebClient. Each caller
 * supplies its own timeouts. Connectors created by this factory use
 * {@code ndots=1} for DNS resolution.
 */
public final class WebClientTransport {
    private WebClientTransport() {
    }

    /**
     * Creates a connector with separate read and connection timeouts. The read
     * timeout limits how long the connection can go without receiving data; it is
     * not an end-to-end request deadline. With {@code ndots=1}, hostnames
     * containing at least one dot are tried as absolute names before DNS search
     * domains are applied.
     *
     * @param readTimeoutMillis       maximum read inactivity in milliseconds
     * @param connectionTimeoutMillis maximum time to establish a TCP connection in
     *                                milliseconds
     * @return the configured connector for use with a WebClient builder
     */
    public static ReactorClientHttpConnector connector(
                                                       int readTimeoutMillis,
                                                       int connectionTimeoutMillis
    ) {
        return new ReactorClientHttpConnector(
                HttpClient.create()
                        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectionTimeoutMillis)
                        .doOnConnected(
                                connection -> connection.addHandlerLast(
                                        new ReadTimeoutHandler(readTimeoutMillis, TimeUnit.MILLISECONDS)
                                )
                        )
                        .resolver(resolver -> resolver.ndots(1))
        );
    }
}
