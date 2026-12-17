package it.pagopa.ecommerce.commons.client;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.netty.Connection;
import reactor.netty.http.client.HttpClient;
import reactor.netty.http.client.HttpClientConfig;
import reactor.netty.transport.NameResolverProvider;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class WebClientTransportTest {

    @Test
    void shouldCreateConnector() {
        ReactorClientHttpConnector connector = WebClientTransport.connector(1000, 2000);

        assertNotNull(connector);
    }

    @Test
    void shouldConfigureConnectionTimeout() {
        int connectionTimeoutMillis = 1500;
        ReactorClientHttpConnector connector = WebClientTransport.connector(1000, connectionTimeoutMillis);
        HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(connector, "httpClient");
        HttpClientConfig configuration = httpClient.configuration();
        Map<io.netty.channel.ChannelOption<?>, ?> options = configuration.options();

        assertEquals(connectionTimeoutMillis, options.get(ChannelOption.CONNECT_TIMEOUT_MILLIS));
    }

    @Test
    void shouldAddReadTimeoutHandlerWithConfiguredTimeout() {
        int readTimeoutMillis = 1500;
        ReactorClientHttpConnector connector = WebClientTransport.connector(readTimeoutMillis, 2000);
        HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(connector, "httpClient");
        HttpClientConfig configuration = httpClient.configuration();
        Connection connection = mock(Connection.class);

        configuration.doOnConnected().accept(connection);

        org.mockito.ArgumentCaptor<ChannelHandler> handlerCaptor = org.mockito.ArgumentCaptor
                .forClass(ChannelHandler.class);
        verify(connection).addHandlerLast(handlerCaptor.capture());
        ReadTimeoutHandler readTimeoutHandler = (ReadTimeoutHandler) handlerCaptor.getValue();
        assertEquals(readTimeoutMillis, readTimeoutHandler.getReaderIdleTimeInMillis());
    }

    @Test
    void shouldConfigureNdotsForDnsResolution() {
        ReactorClientHttpConnector connector = WebClientTransport.connector(1000, 2000);
        HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(connector, "httpClient");
        HttpClientConfig configuration = httpClient.configuration();
        NameResolverProvider resolverProvider = configuration.getNameResolverProvider();

        assertEquals(1, resolverProvider.ndots());
    }
}
