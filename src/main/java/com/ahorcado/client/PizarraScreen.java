package com.ahorcado.client;

import com.ahorcado.Board;
import com.ahorcado.entity.PizarraEntity;
import com.ahorcado.net.ModNetwork;
import com.ahorcado.net.Packets;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Pantalla de dibujo: 14 colores, goma, grosor con la rueda, botón de borrar todo. Clic derecho = goma. */
public class PizarraScreen extends Screen {
    private final PizarraEntity board;
    private int cx, cy, cs;           // origen y escala del lienzo en pantalla
    private int palY;
    private int sel = 2;              // 0 = goma, 1..14 = color
    private int brush = 2;            // 1..10
    private int lx = -1, ly = -1, curVal;
    private boolean drawing;
    private final List<Integer> pending = new ArrayList<>();

    public PizarraScreen(PizarraEntity board) {
        super(Component.literal("Pizarra"));
        this.board = board;
    }

    @Override
    protected void init() {
        cs = Math.max(1, Math.min((int) (width * 0.9) / Board.W, (int) (height * 0.66) / Board.H));
        cx = (width - Board.W * cs) / 2;
        cy = 8;
        palY = cy + Board.H * cs + 10;
        addRenderableWidget(Button.builder(Component.literal("Borrar todo"), b -> {
            Arrays.fill(board.pixels, (byte) 0);
            ModNetwork.CHANNEL.sendToServer(new Packets.Draw(board.getId(), -1, new int[0]));
        }).bounds(width / 2 - 45, palY + 30, 90, 20).build());
    }

    private int palX(int i) { return (width - (15 * 22 - 4)) / 2 + i * 22; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.fill(cx - 3, cy - 3, cx + Board.W * cs + 3, cy + Board.H * cs + 3, 0xFF5A3A1A);
        g.fill(cx, cy, cx + Board.W * cs, cy + Board.H * cs, 0xFF1E2B22);
        byte[] px = board.pixels;
        for (int y = 0; y < Board.H; y++) {
            int x = 0;
            while (x < Board.W) {
                byte v = px[y * Board.W + x];
                int x2 = x;
                while (x2 < Board.W && px[y * Board.W + x2] == v) x2++;
                if (v > 0 && v <= Board.PALETTE.length)
                    g.fill(cx + x * cs, cy + y * cs, cx + x2 * cs, cy + (y + 1) * cs, Board.PALETTE[v - 1]);
                x = x2;
            }
        }
        for (int i = 0; i <= 14; i++) {
            int x = palX(i);
            int color = i == 0 ? 0xFF444444 : Board.PALETTE[i - 1];
            if (i == sel) g.fill(x - 2, palY - 2, x + 20, palY + 20, 0xFFFFFFFF);
            g.fill(x, palY, x + 18, palY + 18, 0xFF000000);
            g.fill(x + 1, palY + 1, x + 17, palY + 17, color);
            if (i == 0) g.drawCenteredString(font, "X", x + 9, palY + 5, 0xFFFFFFFF);
        }
        g.drawString(font, "Grosor: " + brush + "  (rueda del ratón)   Clic derecho: goma", cx, palY + 36, 0xFFFFFFFF, false);
        super.render(g, mx, my, pt);
    }

    private int cellX(double mx) { return Mth.clamp((int) Math.floor((mx - cx) / cs), 0, Board.W - 1); }
    private int cellY(double my) { return Mth.clamp((int) Math.floor((my - cy) / cs), 0, Board.H - 1); }
    private boolean inCanvas(double mx, double my) { return mx >= cx && my >= cy && mx < cx + Board.W * cs && my < cy + Board.H * cs; }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (super.mouseClicked(mx, my, btn)) return true;
        if (my >= palY && my < palY + 18 && btn == 0)
            for (int i = 0; i <= 14; i++) if (mx >= palX(i) && mx < palX(i) + 18) { sel = i; return true; }
        if (inCanvas(mx, my) && (btn == 0 || btn == 1)) {
            curVal = btn == 1 ? 0 : sel;
            drawing = true;
            lx = -1;
            strokeTo(mx, my);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (drawing) { strokeTo(mx, my); return true; }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        if (drawing) { drawing = false; lx = -1; flush(); return true; }
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        brush = Mth.clamp(brush + (delta > 0 ? 1 : -1), 1, 10);
        return true;
    }

    private void strokeTo(double mx, double my) {
        int gx = cellX(mx), gy = cellY(my);
        if (lx < 0) { stamp(gx, gy); }
        else {  // Bresenham entre el punto anterior y el actual
            int x0 = lx, y0 = ly, dx = Math.abs(gx - x0), dy = -Math.abs(gy - y0);
            int sx = x0 < gx ? 1 : -1, sy = y0 < gy ? 1 : -1, err = dx + dy;
            while (true) {
                stamp(x0, y0);
                if (x0 == gx && y0 == gy) break;
                int e2 = 2 * err;
                if (e2 >= dy) { err += dy; x0 += sx; }
                if (e2 <= dx) { err += dx; y0 += sy; }
            }
        }
        lx = gx; ly = gy;
        if (pending.size() >= 512) flush();
    }

    private void stamp(int gx, int gy) {
        int r = brush - 1;
        for (int dy = -r; dy <= r; dy++)
            for (int dx = -r; dx <= r; dx++) {
                if (dx * dx + dy * dy > r * r + r) continue;
                int x = gx + dx, y = gy + dy;
                if (x < 0 || y < 0 || x >= Board.W || y >= Board.H) continue;
                int i = y * Board.W + x;
                if (board.pixels[i] != curVal) { board.pixels[i] = (byte) curVal; pending.add(i); }
            }
    }

    private void flush() {
        if (pending.isEmpty()) return;
        int[] arr = pending.stream().mapToInt(Integer::intValue).toArray();
        pending.clear();
        ModNetwork.CHANNEL.sendToServer(new Packets.Draw(board.getId(), curVal, arr));
    }

    @Override public void tick() { flush(); }
    @Override public boolean isPauseScreen() { return false; }
}
