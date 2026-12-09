package io.netty.handler.codec.compression;

import com.tencent.bugly.BuglyStrategy;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.util.List;

/* loaded from: classes2.dex */
public class Bzip2Decoder extends ByteToMessageDecoder {
    private int blockCRC;
    private Bzip2BlockDecompressor blockDecompressor;
    private int blockSize;
    private Bzip2HuffmanStageDecoder huffmanStageDecoder;
    private int streamCRC;
    private State currentState = State.INIT;
    private final Bzip2BitReader reader = new Bzip2BitReader();

    /* loaded from: classes2.dex */
    private enum State {
        INIT,
        INIT_BLOCK,
        INIT_BLOCK_PARAMS,
        RECEIVE_HUFFMAN_USED_MAP,
        RECEIVE_HUFFMAN_USED_BITMAPS,
        RECEIVE_SELECTORS_NUMBER,
        RECEIVE_SELECTORS,
        RECEIVE_HUFFMAN_LENGTH,
        DECODE_HUFFMAN_DATA,
        EOF
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Code restructure failed: missing block: B:106:0x01b0, code lost:
    
        r5[r9][r10] = (byte) r7;
        r10 = r10 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:158:0x0247, code lost:
    
        throw new io.netty.handler.codec.compression.DecompressionException("incorrect selectors number");
     */
    /* JADX WARN: Code restructure failed: missing block: B:167:0x0257, code lost:
    
        throw new io.netty.handler.codec.compression.DecompressionException("incorrect huffman groups number");
     */
    /* JADX WARN: Code restructure failed: missing block: B:178:0x025f, code lost:
    
        throw new io.netty.handler.codec.compression.DecompressionException("bad block header");
     */
    /* JADX WARN: Code restructure failed: missing block: B:19:0x0267, code lost:
    
        throw new io.netty.handler.codec.compression.DecompressionException("block size is invalid");
     */
    /* JADX WARN: Failed to find 'out' block for switch in B:7:0x0021. Please report as an issue. */
    /* JADX WARN: Removed duplicated region for block: B:119:0x01e7  */
    /* JADX WARN: Removed duplicated region for block: B:122:0x01fd  */
    /* JADX WARN: Removed duplicated region for block: B:141:0x01fc A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:143:0x01de A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:160:0x013b A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:170:0x00e9 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:172:0x00c8 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:174:0x00a8 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:40:0x00a9  */
    /* JADX WARN: Removed duplicated region for block: B:43:0x00c9  */
    /* JADX WARN: Removed duplicated region for block: B:46:0x00ea  */
    /* JADX WARN: Removed duplicated region for block: B:71:0x013c  */
    /* JADX WARN: Removed duplicated region for block: B:78:0x015b  */
    /* JADX WARN: Removed duplicated region for block: B:93:0x018b  */
    @Override // io.netty.handler.codec.ByteToMessageDecoder
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        Bzip2BlockDecompressor bzip2BlockDecompressor;
        int i;
        int i2;
        int i3;
        int length;
        int i4;
        int bitCount;
        int i5;
        if (byteBuf.isReadable()) {
            Bzip2BitReader bzip2BitReader = this.reader;
            bzip2BitReader.setByteBuf(byteBuf);
            while (true) {
                int i6 = 16;
                boolean z = false;
                switch (AnonymousClass1.$SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State[this.currentState.ordinal()]) {
                    case 1:
                        if (byteBuf.readableBytes() < 4) {
                            return;
                        }
                        if (byteBuf.readUnsignedMedium() != 4348520) {
                            throw new DecompressionException("Unexpected stream identifier contents. Mismatched bzip2 protocol version?");
                        }
                        int readByte = byteBuf.readByte() - 48;
                        if (readByte >= 1 && readByte <= 9) {
                            this.blockSize = readByte * BuglyStrategy.a.MAX_USERDATA_VALUE_LENGTH;
                            this.streamCRC = 0;
                            this.currentState = State.INIT_BLOCK;
                        }
                        break;
                    case 2:
                        if (!bzip2BitReader.hasReadableBytes(10)) {
                            return;
                        }
                        int readBits = bzip2BitReader.readBits(24);
                        int readBits2 = bzip2BitReader.readBits(24);
                        if (readBits == 1536581 && readBits2 == 3690640) {
                            if (bzip2BitReader.readInt() != this.streamCRC) {
                                throw new DecompressionException("stream CRC error");
                            }
                            this.currentState = State.EOF;
                        } else if (readBits == 3227993 && readBits2 == 2511705) {
                            this.blockCRC = bzip2BitReader.readInt();
                            this.currentState = State.INIT_BLOCK_PARAMS;
                            if (bzip2BitReader.hasReadableBits(25)) {
                                return;
                            }
                            this.blockDecompressor = new Bzip2BlockDecompressor(this.blockSize, this.blockCRC, bzip2BitReader.readBoolean(), bzip2BitReader.readBits(24), bzip2BitReader);
                            this.currentState = State.RECEIVE_HUFFMAN_USED_MAP;
                            if (bzip2BitReader.hasReadableBits(16)) {
                                return;
                            }
                            this.blockDecompressor.huffmanInUse16 = bzip2BitReader.readBits(16);
                            this.currentState = State.RECEIVE_HUFFMAN_USED_BITMAPS;
                            Bzip2BlockDecompressor bzip2BlockDecompressor2 = this.blockDecompressor;
                            int i7 = bzip2BlockDecompressor2.huffmanInUse16;
                            bitCount = Integer.bitCount(i7);
                            byte[] bArr = bzip2BlockDecompressor2.huffmanSymbolMap;
                            if (bzip2BitReader.hasReadableBits((bitCount * 16) + 3)) {
                                return;
                            }
                            if (bitCount > 0) {
                                int i8 = 0;
                                i5 = 0;
                                while (i8 < i6) {
                                    if (((32768 >>> i8) & i7) != 0) {
                                        int i9 = i8 << 4;
                                        int i10 = 0;
                                        while (i10 < i6) {
                                            if (bzip2BitReader.readBoolean()) {
                                                bArr[i5] = (byte) i9;
                                                i5++;
                                            }
                                            i10++;
                                            i9++;
                                            i6 = 16;
                                        }
                                    }
                                    i8++;
                                    i6 = 16;
                                }
                            } else {
                                i5 = 0;
                            }
                            bzip2BlockDecompressor2.huffmanEndOfBlockSymbol = i5 + 1;
                            int readBits3 = bzip2BitReader.readBits(3);
                            if (readBits3 >= 2 && readBits3 <= 6) {
                                int i11 = i5 + 2;
                                if (i11 > 258) {
                                    throw new DecompressionException("incorrect alphabet size");
                                }
                                this.huffmanStageDecoder = new Bzip2HuffmanStageDecoder(bzip2BitReader, readBits3, i11);
                                this.currentState = State.RECEIVE_SELECTORS_NUMBER;
                                if (bzip2BitReader.hasReadableBits(15)) {
                                    return;
                                }
                                int readBits4 = bzip2BitReader.readBits(15);
                                if (readBits4 >= 1 && readBits4 <= 18002) {
                                    this.huffmanStageDecoder.selectors = new byte[readBits4];
                                    this.currentState = State.RECEIVE_SELECTORS;
                                    Bzip2HuffmanStageDecoder bzip2HuffmanStageDecoder = this.huffmanStageDecoder;
                                    byte[] bArr2 = bzip2HuffmanStageDecoder.selectors;
                                    length = bArr2.length;
                                    Bzip2MoveToFrontTable bzip2MoveToFrontTable = bzip2HuffmanStageDecoder.tableMTF;
                                    for (i4 = bzip2HuffmanStageDecoder.currentSelector; i4 < length; i4++) {
                                        if (!bzip2BitReader.hasReadableBits(6)) {
                                            bzip2HuffmanStageDecoder.currentSelector = i4;
                                            return;
                                        }
                                        int i12 = 0;
                                        while (bzip2BitReader.readBoolean()) {
                                            i12++;
                                        }
                                        bArr2[i4] = bzip2MoveToFrontTable.indexToFront(i12);
                                    }
                                    this.currentState = State.RECEIVE_HUFFMAN_LENGTH;
                                    Bzip2HuffmanStageDecoder bzip2HuffmanStageDecoder2 = this.huffmanStageDecoder;
                                    i = bzip2HuffmanStageDecoder2.totalTables;
                                    byte[][] bArr3 = bzip2HuffmanStageDecoder2.tableCodeLengths;
                                    int i13 = bzip2HuffmanStageDecoder2.alphabetSize;
                                    int i14 = bzip2HuffmanStageDecoder2.currentLength;
                                    boolean z2 = bzip2HuffmanStageDecoder2.modifyLength;
                                    i2 = bzip2HuffmanStageDecoder2.currentGroup;
                                    while (i2 < i) {
                                        if (bzip2BitReader.hasReadableBits(5)) {
                                            if (i14 < 0) {
                                                i14 = bzip2BitReader.readBits(5);
                                            }
                                            i3 = bzip2HuffmanStageDecoder2.currentAlpha;
                                            while (i3 < i13) {
                                                if (bzip2BitReader.isReadable()) {
                                                    while (true) {
                                                        if (z2 || bzip2BitReader.readBoolean()) {
                                                            if (bzip2BitReader.isReadable()) {
                                                                i14 += bzip2BitReader.readBoolean() ? -1 : 1;
                                                                if (bzip2BitReader.isReadable()) {
                                                                    z2 = false;
                                                                } else {
                                                                    z2 = false;
                                                                }
                                                            } else {
                                                                z2 = true;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            bzip2HuffmanStageDecoder2.currentAlpha = 0;
                                            i2++;
                                            i14 = -1;
                                            z2 = false;
                                        } else {
                                            i3 = 0;
                                        }
                                        z = true;
                                        if (!z) {
                                            bzip2HuffmanStageDecoder2.currentGroup = i2;
                                            bzip2HuffmanStageDecoder2.currentLength = i14;
                                            bzip2HuffmanStageDecoder2.currentAlpha = i3;
                                            bzip2HuffmanStageDecoder2.modifyLength = z2;
                                            return;
                                        }
                                        bzip2HuffmanStageDecoder2.createHuffmanDecodingTables();
                                        this.currentState = State.DECODE_HUFFMAN_DATA;
                                        bzip2BlockDecompressor = this.blockDecompressor;
                                        int readerIndex = byteBuf.readerIndex();
                                        if (bzip2BlockDecompressor.decodeHuffmanData(this.huffmanStageDecoder)) {
                                            return;
                                        }
                                        if (byteBuf.readerIndex() == readerIndex && byteBuf.isReadable()) {
                                            bzip2BitReader.refill();
                                        }
                                        ByteBuf buffer = channelHandlerContext.alloc().buffer(bzip2BlockDecompressor.blockLength());
                                        while (true) {
                                            try {
                                                int read = bzip2BlockDecompressor.read();
                                                if (read >= 0) {
                                                    buffer.writeByte(read);
                                                } else {
                                                    int checkCRC = bzip2BlockDecompressor.checkCRC();
                                                    int i15 = this.streamCRC;
                                                    this.streamCRC = checkCRC ^ ((i15 >>> 31) | (i15 << 1));
                                                    list.add(buffer);
                                                    this.currentState = State.INIT_BLOCK;
                                                }
                                            } catch (Throwable th) {
                                                buffer.release();
                                                throw th;
                                            }
                                        }
                                    }
                                    i3 = 0;
                                    if (!z) {
                                    }
                                }
                            }
                        }
                        break;
                    case 3:
                        if (bzip2BitReader.hasReadableBits(25)) {
                        }
                        break;
                    case 4:
                        if (bzip2BitReader.hasReadableBits(16)) {
                        }
                        break;
                    case 5:
                        Bzip2BlockDecompressor bzip2BlockDecompressor22 = this.blockDecompressor;
                        int i72 = bzip2BlockDecompressor22.huffmanInUse16;
                        bitCount = Integer.bitCount(i72);
                        byte[] bArr4 = bzip2BlockDecompressor22.huffmanSymbolMap;
                        if (bzip2BitReader.hasReadableBits((bitCount * 16) + 3)) {
                        }
                        break;
                    case 6:
                        if (bzip2BitReader.hasReadableBits(15)) {
                        }
                        break;
                    case 7:
                        Bzip2HuffmanStageDecoder bzip2HuffmanStageDecoder3 = this.huffmanStageDecoder;
                        byte[] bArr22 = bzip2HuffmanStageDecoder3.selectors;
                        length = bArr22.length;
                        Bzip2MoveToFrontTable bzip2MoveToFrontTable2 = bzip2HuffmanStageDecoder3.tableMTF;
                        while (i4 < length) {
                        }
                        this.currentState = State.RECEIVE_HUFFMAN_LENGTH;
                        Bzip2HuffmanStageDecoder bzip2HuffmanStageDecoder22 = this.huffmanStageDecoder;
                        i = bzip2HuffmanStageDecoder22.totalTables;
                        byte[][] bArr32 = bzip2HuffmanStageDecoder22.tableCodeLengths;
                        int i132 = bzip2HuffmanStageDecoder22.alphabetSize;
                        int i142 = bzip2HuffmanStageDecoder22.currentLength;
                        boolean z22 = bzip2HuffmanStageDecoder22.modifyLength;
                        i2 = bzip2HuffmanStageDecoder22.currentGroup;
                        while (i2 < i) {
                        }
                        i3 = 0;
                        if (!z) {
                        }
                        break;
                    case 8:
                        Bzip2HuffmanStageDecoder bzip2HuffmanStageDecoder222 = this.huffmanStageDecoder;
                        i = bzip2HuffmanStageDecoder222.totalTables;
                        byte[][] bArr322 = bzip2HuffmanStageDecoder222.tableCodeLengths;
                        int i1322 = bzip2HuffmanStageDecoder222.alphabetSize;
                        int i1422 = bzip2HuffmanStageDecoder222.currentLength;
                        boolean z222 = bzip2HuffmanStageDecoder222.modifyLength;
                        i2 = bzip2HuffmanStageDecoder222.currentGroup;
                        while (i2 < i) {
                        }
                        i3 = 0;
                        if (!z) {
                        }
                        break;
                    case 9:
                        bzip2BlockDecompressor = this.blockDecompressor;
                        int readerIndex2 = byteBuf.readerIndex();
                        if (bzip2BlockDecompressor.decodeHuffmanData(this.huffmanStageDecoder)) {
                        }
                        break;
                    case 10:
                        byteBuf.skipBytes(byteBuf.readableBytes());
                        return;
                    default:
                        throw new IllegalStateException();
                }
            }
        }
    }

    /* renamed from: io.netty.handler.codec.compression.Bzip2Decoder$1, reason: invalid class name */
    /* loaded from: classes2.dex */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State;

        static {
            int[] iArr = new int[State.values().length];
            $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State = iArr;
            try {
                iArr[State.INIT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State[State.INIT_BLOCK.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State[State.INIT_BLOCK_PARAMS.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State[State.RECEIVE_HUFFMAN_USED_MAP.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State[State.RECEIVE_HUFFMAN_USED_BITMAPS.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State[State.RECEIVE_SELECTORS_NUMBER.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State[State.RECEIVE_SELECTORS.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State[State.RECEIVE_HUFFMAN_LENGTH.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State[State.DECODE_HUFFMAN_DATA.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$compression$Bzip2Decoder$State[State.EOF.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
        }
    }

    public boolean isClosed() {
        return this.currentState == State.EOF;
    }
}
