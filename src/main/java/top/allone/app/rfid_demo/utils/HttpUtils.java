package top.allone.app.rfid_demo.utils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultFullHttpRequest;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpContent;
import io.netty.handler.codec.http.HttpContentDecompressor;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpHeaderValues;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpObject;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.HttpResponse;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.handler.codec.http.LastHttpContent;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.util.CharsetUtil;

/**
 * 基于Netty的HTTP工具类
 */
public class HttpUtils {

    /**
     * HTTP响应结果封装类
     */
    public static class HttpResponseResult {
        private int statusCode;
        private String content;
        private boolean success;
        private String errorMessage;

        public HttpResponseResult(int statusCode, String content) {
            this.statusCode = statusCode;
            this.content = content;
            this.success = true;
        }

        public HttpResponseResult(String errorMessage) {
            this.errorMessage = errorMessage;
            this.success = false;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getContent() {
            return content;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    /**
     * 异步执行HTTP GET请求
     *
     * @param url 请求URL
     * @return Future<HttpResponseResult> 异步结果
     */
    public static Future<HttpResponseResult> getAsync(String url) {
        return requestAsync(url, HttpMethod.GET, null, null);
    }

    /**
     * 同步执行HTTP GET请求
     *
     * @param url 请求URL
     * @return HttpResponseResult 响应结果
     * @throws ExecutionException
     * @throws InterruptedException
     */
    public static HttpResponseResult get(String url) throws ExecutionException, InterruptedException {
        return getAsync(url).get();
    }

    /**
     * 异步执行HTTP POST请求
     *
     * @param url    请求URL
     * @param params 请求参数
     * @return Future<HttpResponseResult> 异步结果
     */
    public static Future<HttpResponseResult> postAsync(String url, Map<String, String> params) {
        return requestAsync(url, HttpMethod.POST, params, null);
    }

    /**
     * 同步执行HTTP POST请求
     *
     * @param url    请求URL
     * @param params 请求参数
     * @return HttpResponseResult 响应结果
     * @throws ExecutionException
     * @throws InterruptedException
     */
    public static HttpResponseResult post(String url, Map<String, String> params) throws ExecutionException, InterruptedException {
        return postAsync(url, params).get();
    }

    /**
     * 异步执行HTTP POST请求（发送JSON数据）
     *
     * @param url  请求URL
     * @param json JSON数据
     * @return Future<HttpResponseResult> 异步结果
     */
    public static Future<HttpResponseResult> postJsonAsync(String url, String json) {
        Map<String, String> headers = new HashMap<>();
        headers.put(HttpHeaderNames.CONTENT_TYPE.toString(), HttpHeaderValues.APPLICATION_JSON.toString());
        return requestAsync(url, HttpMethod.POST, null, headers, json);
    }

    /**
     * 同步执行HTTP POST请求（发送JSON数据）
     *
     * @param url  请求URL
     * @param json JSON数据
     * @return HttpResponseResult 响应结果
     * @throws ExecutionException
     * @throws InterruptedException
     */
    public static HttpResponseResult postJson(String url, String json) throws ExecutionException, InterruptedException {
        return postJsonAsync(url, json).get();
    }

    /**
     * 异步执行HTTP请求
     *
     * @param url     请求URL
     * @param method  HTTP方法
     * @param params  请求参数
     * @param headers 请求头
     * @return Future<HttpResponseResult> 异步结果
     */
    public static Future<HttpResponseResult> requestAsync(String url, HttpMethod method, Map<String, String> params, Map<String, String> headers) {
        return requestAsync(url, method, params, headers, null);
    }

    /**
     * 异步执行HTTP请求
     *
     * @param url     请求URL
     * @param method  HTTP方法
     * @param params  请求参数
     * @param headers 请求头
     * @param body    请求体
     * @return Future<HttpResponseResult> 异步结果
     */
    public static Future<HttpResponseResult> requestAsync(String url, HttpMethod method, Map<String, String> params, Map<String, String> headers, String body) {
        CompletableFuture<HttpResponseResult> future = new CompletableFuture<>();

        try {
            // 解析URL
            String[] urlParts = url.replace("http://", "").split("/", 2);
            String hostPort = urlParts[0];
            String path = "/";

            if (urlParts.length > 1) {
                path = "/" + urlParts[1];
            }

            String[] hostPortParts = hostPort.split(":");
            String host = hostPortParts[0];
            int port = 80;

            if (hostPortParts.length > 1) {
                port = Integer.parseInt(hostPortParts[1]);
            }

            // 处理GET参数
            if (method == HttpMethod.GET && params != null && !params.isEmpty()) {
                StringBuilder queryString = new StringBuilder();
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    if (queryString.length() > 0) {
                        queryString.append("&");
                    }
                    queryString.append(URLEncoder.encode(entry.getKey(), "UTF-8"))
                            .append("=")
                            .append(URLEncoder.encode(entry.getValue(), "UTF-8"));
                }

                if (path.contains("?")) {
                    path += "&" + queryString.toString();
                } else {
                    path += "?" + queryString.toString();
                }
            }

            // 构造请求体
            String requestBody = body;
            if (requestBody == null && method == HttpMethod.POST && params != null && !params.isEmpty()) {
                StringBuilder bodyBuilder = new StringBuilder();
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    if (bodyBuilder.length() > 0) {
                        bodyBuilder.append("&");
                    }
                    bodyBuilder.append(URLEncoder.encode(entry.getKey(), "UTF-8"))
                            .append("=")
                            .append(URLEncoder.encode(entry.getValue(), "UTF-8"));
                }
                requestBody = bodyBuilder.toString();
            }

            // 启动Netty客户端
            EventLoopGroup workerGroup = new NioEventLoopGroup();
            try {
                Bootstrap bootstrap = new Bootstrap();
                HttpClientHandler handler = new HttpClientHandler(future, method, path, headers, requestBody);

                bootstrap.group(workerGroup)
                        .channel(NioSocketChannel.class)
                        .option(ChannelOption.SO_KEEPALIVE, true)
                        .handler(new ChannelInitializer<SocketChannel>() {
                            @Override
                            public void initChannel(SocketChannel ch) {
                                ch.pipeline()
                                        .addLast(new ReadTimeoutHandler(30))
                                        .addLast(new HttpClientCodec())
                                        .addLast(new HttpContentDecompressor())
                                        .addLast(handler);
                            }
                        });

                // 连接并发送请求
                ChannelFuture channelFuture = bootstrap.connect(host, port);
                channelFuture.addListener(future1 -> {
                    if (future1.isSuccess()) {
                        handler.setChannel(channelFuture.channel());
                    } else {
                        workerGroup.shutdownGracefully();
                        future.complete(new HttpResponseResult("连接失败: " + future1.cause().getMessage()));
                    }
                });
            } catch (Exception e) {
                workerGroup.shutdownGracefully();
                future.complete(new HttpResponseResult("请求异常: " + e.getMessage()));
            }
        } catch (Exception e) {
            future.complete(new HttpResponseResult("URL解析错误: " + e.getMessage()));
        }

        return future;
    }

    /**
     * Netty HTTP客户端处理器
     */
    private static class HttpClientHandler extends SimpleChannelInboundHandler<HttpObject> {
        private final CompletableFuture<HttpResponseResult> future;
        private final HttpMethod method;
        private final String path;
        private final Map<String, String> headers;
        private final String body;
        private Channel channel;
        private final StringBuilder content = new StringBuilder();
        private volatile boolean responseCompleted = false;
        private final Semaphore semaphore = new Semaphore(0);

        public HttpClientHandler(CompletableFuture<HttpResponseResult> future, HttpMethod method, String path, Map<String, String> headers, String body) {
            this.future = future;
            this.method = method;
            this.path = path;
            this.headers = headers != null ? new HashMap<>(headers) : new HashMap<>();
            this.body = body;
        }

        public void setChannel(Channel channel) {
            this.channel = channel;

            // 构造HTTP请求
            HttpRequest request = new DefaultFullHttpRequest(HttpVersion.HTTP_1_1, method, path);

            // 设置请求头
            request.headers().set(HttpHeaderNames.HOST, channel.remoteAddress().toString().substring(1).split(":")[0]);
            request.headers().set(HttpHeaderNames.CONNECTION, HttpHeaderValues.CLOSE);

            // 添加自定义请求头
            for (Map.Entry<String, String> header : this.headers.entrySet()) {
                request.headers().set(header.getKey(), header.getValue());
            }

            // 设置请求体
            if (body != null && !body.isEmpty()) {
                if (!request.headers().contains(HttpHeaderNames.CONTENT_TYPE)) {
                    request.headers().set(HttpHeaderNames.CONTENT_TYPE, "application/x-www-form-urlencoded");
                }
                request.headers().set(HttpHeaderNames.CONTENT_LENGTH, body.getBytes(CharsetUtil.UTF_8).length);

                // 发送请求行和头部
                channel.write(request);

                // 发送请求体
                channel.writeAndFlush(Unpooled.copiedBuffer(body, CharsetUtil.UTF_8));
            } else {
                request.headers().set(HttpHeaderNames.CONTENT_LENGTH, 0);
                // 发送请求
                channel.writeAndFlush(request);
            }
        }

        @Override
        public void channelRead0(ChannelHandlerContext ctx, HttpObject msg) {
            if (msg instanceof HttpResponse) {
                HttpResponse response = (HttpResponse) msg;
                if (response.status().equals(HttpResponseStatus.CONTINUE)) {
                    return;
                }
            }

            if (msg instanceof HttpContent) {
                HttpContent content = (HttpContent) msg;
                this.content.append(content.content().toString(CharsetUtil.UTF_8));

                if (msg instanceof LastHttpContent) {
                    responseCompleted = true;
                    semaphore.release();
                }
            }
        }

        @Override
        public void channelInactive(ChannelHandlerContext ctx) {
            completeRequest();
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            ctx.close();
            if (!future.isDone()) {
                future.complete(new HttpResponseResult("网络异常: " + cause.getMessage()));
            }
        }

        private void completeRequest() {
            if (!responseCompleted) {
                try {
                    // 等待最多5秒
                    semaphore.tryAcquire(5, java.util.concurrent.TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            if (!future.isDone()) {
                future.complete(new HttpResponseResult(200, content.toString()));
            }

            // 关闭资源
            if (channel != null) {
                channel.close();
            }
        }
    }
}