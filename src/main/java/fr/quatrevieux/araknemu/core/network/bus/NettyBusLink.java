/*
 * This file is part of Araknemu.
 *
 * Araknemu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Araknemu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Araknemu.  If not, see <https://www.gnu.org/licenses/>.
 *
 * Copyright (c) 2017-2026 Leor Finacre
 */

package fr.quatrevieux.araknemu.core.network.bus;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.util.CharsetUtil;

import java.util.function.Supplier;

/**
 * Bus connection using a netty channel
 */
public final class NettyBusLink implements BusLink {
    private final Channel channel;

    public NettyBusLink(Channel channel) {
        this.channel = channel;
    }

    @Override
    public void send(String message) {
        channel.writeAndFlush(message + "\n");
    }

    @Override
    public void close() {
        channel.close();
    }

    @Override
    public boolean isOpen() {
        return channel.isActive();
    }

    @Override
    public String toString() {
        return String.valueOf(channel.remoteAddress());
    }

    /**
     * Configure the channel pipeline of a bus connection
     *
     * @param listeners Create the listener of each new connection
     */
    public static ChannelInitializer<Channel> initializer(Supplier<BusListener> listeners) {
        return new ChannelInitializer<Channel>() {
            @Override
            protected void initChannel(Channel channel) {
                channel.pipeline()
                    .addLast(new LineBasedFrameDecoder(BusProtocol.MAX_LENGTH))
                    .addLast(new StringDecoder(CharsetUtil.UTF_8))
                    .addLast(new StringEncoder(CharsetUtil.UTF_8))
                    .addLast(new Handler(new NettyBusLink(channel), listeners.get()))
                ;
            }
        };
    }

    private static final class Handler extends SimpleChannelInboundHandler<String> {
        private final BusLink link;
        private final BusListener listener;

        private Handler(BusLink link, BusListener listener) {
            this.link = link;
            this.listener = listener;
        }

        @Override
        public void channelActive(ChannelHandlerContext ctx) {
            listener.opened(link);
        }

        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String message) {
            listener.received(link, message.trim());
        }

        @Override
        public void channelInactive(ChannelHandlerContext ctx) {
            listener.closed(link);
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            ctx.close();
        }
    }
}
