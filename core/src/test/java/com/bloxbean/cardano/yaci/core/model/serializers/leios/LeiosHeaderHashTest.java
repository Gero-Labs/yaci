package com.bloxbean.cardano.yaci.core.model.serializers.leios;

import co.nstant.in.cbor.model.ByteString;
import com.bloxbean.cardano.yaci.core.config.YaciConfig;
import com.bloxbean.cardano.yaci.core.model.serializers.BlockHeaderSerializer;
import com.bloxbean.cardano.yaci.core.model.serializers.BlockSerializer;
import com.bloxbean.cardano.yaci.core.util.HexUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

/** Public Musashi BlockFetch capture from December 8, 2026, slots 478362 and 478383. */
@Isolated
class LeiosHeaderHashTest {
    private final boolean original = YaciConfig.INSTANCE.isLeiosHeaderHashEnabled();

    @AfterEach
    void restoreHashRule() {
        YaciConfig.INSTANCE.setLeiosHeaderHashEnabled(original);
    }

    @Test
    void headerAndBlockDecodersAgreeWithThePublicChain() throws IOException {
        YaciConfig.INSTANCE.setLeiosHeaderHashEnabled(true);
        var parent = BlockHeaderSerializer.INSTANCE.deserializeDI(
                new ByteString(fixture("/leios/w49/header-22890.hex"))).getHeaderBody();
        byte[] bytes = fixture("/leios/w49/block-22891.hex");
        var child = BlockSerializer.INSTANCE.deserialize(bytes).getHeader().getHeaderBody();
        assertThat(parent.getBlockHash()).isEqualTo("0bf3620a5b09f24b73837a8858b39adc036046973b0b4d0b2e5bea5bab61c6e6");
        assertThat(child.getPrevHash()).isEqualTo(parent.getBlockHash());
        assertThat(child.getBlockHash()).isEqualTo("73d76731106df5e68402f255767b91890899e6005eb1f181f6bb7dc04713e01c");
        assertThat(BlockHeaderSerializer.INSTANCE.deserializeHeaderOfBlock(bytes).getHeaderBody().getBlockHash())
                .isEqualTo(child.getBlockHash());
    }

    @Test
    void keepsPrototypeHashesAndLeavesConwayUnchanged() throws IOException {
        YaciConfig.INSTANCE.setLeiosHeaderHashEnabled(false);
        assertThat(hash("/leios/w42/block-10026.hex"))
                .isEqualTo("bf19d09bbed577c5a4fa1899637d913e5fec4a75dab79f5a5f29d63f7d6fd8a8");
        for (boolean enabled : new boolean[]{false, true}) {
            YaciConfig.INSTANCE.setLeiosHeaderHashEnabled(enabled);
            assertThat(hash("/block/preview_definite_length_4134992.txt"))
                    .isEqualTo("3b45e100e004ce53b50a255f899f5babf716a341dbe921a19d5a95c7498c1660");
        }
    }

    private String hash(String path) throws IOException {
        return BlockHeaderSerializer.INSTANCE.deserializeHeaderOfBlock(fixture(path)).getHeaderBody().getBlockHash();
    }

    private byte[] fixture(String path) throws IOException {
        try (var in = Objects.requireNonNull(getClass().getResourceAsStream(path), path)) {
            return HexUtil.decodeHexString(new String(in.readAllBytes(), StandardCharsets.US_ASCII).strip());
        }
    }
}
