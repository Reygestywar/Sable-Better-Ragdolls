package dev.serinasya.ragdollmodelcompat.compat;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.serinasya.ragdollmodelcompat.ClientConfig;
import dev.serinasya.ragdollmodelcompat.Installed;
import dev.serinasya.ragdollmodelcompat.JointLimits;
import dev.serinasya.ragdollmodelcompat.LimbPose;
import dev.serinasya.ragdollmodelcompat.RagdollModelCompatCommon;
import java.lang.ref.Reference;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class YsmPoser {
    private static final String YSM_PACKAGE = "com.elfmcys.";
    private static final int MAX_NODES = 200_000;
    private static final int MAX_DEPTH = 18;
    private static final int CLOSE_STEPS = 4;
    private static final int PEEK = 1024;
    private static final int CHAIN = 24;
    private static final long NEW_EPISODE_TICKS = 10L;
    private static final long RESCAN_MS = 3_000L;
    private static final long RETRY_MS = 10_000L;
    private static final String[][][] ROLE_NAMES = {
            {{"head", "allhead"}, {"leftarm"}, {"rightarm"}, {"leftleg"}, {"rightleg"}},
            {{"head", "allhead"}, {"armleft", "larm", "arml"}, {"armright", "rarm", "armr"},
                    {"legleft", "lleg", "legl"}, {"legright", "rleg", "legr"}},
            {{"tb", "atba"}, {"zs"}, {"ys"}, {"ztz"}, {"ytz"}}};
    private static final String[][] THIGHS = {{"thighleft", "leftthigh"}, {"thighright", "rightthigh"}};
    private static final Set<String> STILL_NAMES = Set.of("root", "mroot", "allbody", "mallbody", "upbody", "mupbody",
            "upperbody", "mupperbody", "downbody", "mdownbody", "body", "allhead", "mhead", "arm", "leg",
            "leftforearm", "rightforearm", "lefthand", "righthand", "leftlowerleg", "rightlowerleg", "leftfoot",
            "rightfoot");
    private static final Set<String> STILL_INITIALS = Set.of("tjpi", "aawxllzaa", "jjj", "jsjj", "sthtb", "ssarm", "exljtz",
            "exljtz2", "gjjb", "gjjb2", "jz", "jz2", "szho", "szho2");

    private record Slot(Object bone, Field arrayField, float[] array, int at, float[] rest) {}

    private record Rig(Slot[] slots, int frame, Slot[] still) {}

    private static final Map<UUID, Rig> RIGS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> SCANNED_AT = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_USED = new HashMap<>();
    private static final Map<Class<?>, Boolean> BONE_SHAPED = new ConcurrentHashMap<>();
    private static volatile boolean scanRunning;
    private static volatile List<Field> staticFields;
    private static boolean broken;
    private static boolean saidEpicYsm;

    private static Rig drawRig;
    private static LimbPose.Bends drawBends;
    private static boolean written;
    private static float[][] wrote = new float[5][6];
    private static float[][] base = new float[5][6];
    private static boolean[] touched = new boolean[5];

    private YsmPoser() {}

    public static MultiBufferSource begin(Player player, LimbPose.Bends bends, long gameTime, MultiBufferSource buffer) {
        drawRig = null;
        drawBends = null;
        written = false;
        if (broken || bends == null || player == null) return buffer;
        try {
            if (Installed.EPIC_YSM) {
                if (!saidEpicYsm) {
                    saidEpicYsm = true;
                    RagdollModelCompatCommon.LOG.info("epicysm is installed and moves Yes Steve Model characters itself");
                }
                return buffer;
            }
            UUID id = player.getUUID();
            Long last = LAST_USED.put(id, gameTime);
            boolean newEpisode = last == null || gameTime < last || gameTime - last > NEW_EPISODE_TICKS;
            Rig rig = RIGS.get(id);
            if (rig != null && !stillValid(rig)) {
                RIGS.remove(id);
                rig = null;
            }
            long nowMs = System.currentTimeMillis();
            Long scanned = SCANNED_AT.get(id);
            long age = scanned == null ? Long.MAX_VALUE : nowMs - scanned;
            if (!scanRunning && ((rig == null && age > RETRY_MS) || (rig != null && newEpisode && age > RESCAN_MS))) {
                startScan(player, nowMs);
            }
            if (rig == null) return buffer;
            drawRig = rig;
            drawBends = bends;
            return new PosingBuffer(buffer);
        } catch (Throwable t) {
            fail(t);
            return buffer;
        }
    }

    public static void end() {
        try {
            if (written && drawRig != null) {
                for (int i = 0; i < touched.length; i++) {
                    if (!touched[i]) continue;
                    Slot s = i < 5 ? drawRig.slots()[i] : drawRig.still()[i - 5];
                    for (int k = 0; k < 6; k++) {
                        if (s.array()[s.at() + k] == wrote[i][k]) s.array()[s.at() + k] = base[i][k];
                    }
                }
            }
        } catch (Throwable t) {
            fail(t);
        } finally {
            drawRig = null;
            drawBends = null;
            written = false;
        }
    }

    public static void forgetAll() {
        RIGS.clear();
        SCANNED_AT.clear();
        LAST_USED.clear();
    }

    private static void pose() {
        if (written || drawRig == null || drawBends == null) return;
        written = true;
        try {
            float[] sign = signs(drawRig.frame());
            int all = 5 + drawRig.still().length;
            if (wrote.length != all) {
                wrote = new float[all][6];
                base = new float[all][6];
                touched = new boolean[all];
            }
            Arrays.fill(touched, false);
            for (int i = 5; i < all; i++) {
                Slot s = drawRig.still()[i - 5];
                put(i, s, s.rest()[0], s.rest()[1], s.rest()[2], true);
            }
            Quaternionf[] bend = {drawBends.head(), drawBends.leftArm(), drawBends.rightArm(),
                    drawBends.leftLeg(), drawBends.rightLeg()};
            for (int i = 0; i < 5; i++) {
                Slot s = drawRig.slots()[i];
                if (s == null || bend[i] == null) continue;
                Quaternionf b = bend[i];
                Quaternionf turn = new Quaternionf(b.x * sign[0], b.y * sign[1], b.z * sign[2], b.w);
                float[] a = s.array(), rest = s.rest();
                int at = s.at();
                if (rest != null) turn.mul(new Quaternionf().rotationZYX(rest[2], rest[1], rest[0]));
                Vector3f e = JointLimits.angles(turn);
                if (rest != null) put(i, s, e.x, e.y, e.z, true);
                else put(i, s, a[at] + e.x, a[at + 1] + e.y, a[at + 2] + e.z, false);
            }
        } catch (Throwable t) {
            fail(t);
        }
    }

    private static float[] signs(int frame) {
        return frame > 0 ? new float[] {-1f, 1f, -1f} : new float[] {-1f, -1f, 1f};
    }

    private static int frameOf(Object[] bones) {
        for (int i = 1; i <= 3; i += 2) {
            Object left = bones[i], right = bones[i + 1];
            if (left == null || right == null || left.getClass() != right.getClass()) continue;
            try {
                for (Class<?> t = left.getClass(); t != null && t.getName().startsWith(YSM_PACKAGE); t = t.getSuperclass()) {
                    for (Field f : declared(t)) {
                        if (Modifier.isStatic(f.getModifiers()) || f.getType() != float.class || !f.trySetAccessible()) continue;
                        float l = f.getFloat(left), r = f.getFloat(right);
                        float m = Math.max(Math.abs(l), Math.abs(r));
                        if (m > 0.5f && l * r < 0 && Math.abs(l + r) < 0.35f * m) return l > 0 ? 1 : -1;
                    }
                }
            } catch (Throwable ignored) {}
        }
        return 0;
    }

    private static boolean stillValid(Rig rig) {
        try {
            for (Slot s : rig.slots()) {
                if (s != null && s.arrayField().get(s.bone()) != s.array()) return false;
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void fail(Throwable t) {
        if (broken) return;
        broken = true;
        RagdollModelCompatCommon.LOG.warn("Yes Steve Model limb posing failed, turned off for this session (the model stays stiff)", t);
    }

    private static void startScan(Player player, long nowMs) {
        UUID id = player.getUUID();
        SCANNED_AT.put(id, nowMs);
        List<Object> seeds = new ArrayList<>();
        seeds.add(player);
        seeds.addAll(staticSeeds());
        String name = player.getGameProfile().getName();
        boolean log = ClientConfig.DEBUG_LOG.get();
        scanRunning = true;
        Thread t = new Thread(() -> {
            try {
                scan(player, id, name, seeds, log);
            } catch (Throwable e) {
                RagdollModelCompatCommon.LOG.warn("Yes Steve Model bone search failed for {} (model stays stiff)", name, e);
            } finally {
                scanRunning = false;
            }
        }, "Better Ragdolls bone search");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    public static void prepare() {
        Thread t = new Thread(() -> staticFields = findStaticFields(), "Better Ragdolls YSM fields");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    private static List<Field> findStaticFields() {
        List<Field> fields = new ArrayList<>();
        try {
            IModFileInfo info = ModList.get().getModFileById("yes_steve_model");
            ModFileScanData data = info == null ? null : info.getFile().getScanResult();
            if (data != null) {
                ClassLoader loader = YsmPoser.class.getClassLoader();
                for (ModFileScanData.ClassData c : data.getClasses()) {
                    String cn = c.clazz().getClassName();
                    if (!cn.startsWith(YSM_PACKAGE) || cn.contains(".mixin.")) continue;
                    try {
                        Class<?> type = Class.forName(cn, false, loader);
                        for (Field f : declared(type)) {
                            if (Modifier.isStatic(f.getModifiers()) && !f.getType().isPrimitive() && f.trySetAccessible()) fields.add(f);
                        }
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return fields;
    }

    private static List<Object> staticSeeds() {
        if (staticFields == null) staticFields = findStaticFields();
        List<Object> out = new ArrayList<>();
        for (Field f : staticFields) {
            try {
                Object v = f.get(null);
                if (v != null) out.add(v);
            } catch (Throwable ignored) {}
        }
        return out;
    }

    private record Candidate(Object owner, Object[] bones, boolean complete) {}

    private static void scan(Player player, UUID id, String name, List<Object> seeds, boolean log) {
        long t0 = System.nanoTime();
        Map<Object, Object> parent = new IdentityHashMap<>();
        Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<Object> holders = Collections.newSetFromMap(new IdentityHashMap<>());
        List<Candidate> candidates = new ArrayList<>();
        ArrayDeque<Object> queue = new ArrayDeque<>();
        Map<Object, Integer> depth = new IdentityHashMap<>();
        for (Object s : seeds) {
            if (s != null && seen.add(s)) {
                queue.add(s);
                depth.put(s, 0);
            }
        }
        ArrayDeque<Object> close = new ArrayDeque<>();
        Map<Object, Integer> steps = new IdentityHashMap<>();
        Set<Object> done = Collections.newSetFromMap(new IdentityHashMap<>());
        int nodes = 0, looked = 0;
        while (!(queue.isEmpty() && close.isEmpty()) && nodes < MAX_NODES) {
            if (close.isEmpty() && candidates.size() + holders.size() != looked) {
                looked = candidates.size() + holders.size();
                boolean beside = false;
                for (Candidate c : candidates) beside |= c.complete() && distanceToPlayer(parent, c.owner(), holders, player) <= 1;
                if (beside) break;
            }
            Object o = close.isEmpty() ? queue.poll() : close.poll();
            if (!done.add(o)) continue;
            nodes++;
            int dep = depth.getOrDefault(o, 0);
            List<Object> children = new ArrayList<>();
            Class<?> c = o.getClass();
            try {
                if (o == player) {
                    for (Class<?> t = c; t != null && t != Object.class; t = t.getSuperclass()) addFieldValues(o, t, children);
                } else if (c.isArray()) {
                    if (!c.getComponentType().isPrimitive()) {
                        int n = Math.min(Array.getLength(o), PEEK);
                        for (int i = 0; i < n; i++) children.add(Array.get(o, i));
                    }
                } else if (o instanceof Map<?, ?> m) {
                    int i = 0;
                    for (Map.Entry<?, ?> e : m.entrySet()) {
                        if (i++ >= PEEK) break;
                        Object k = e.getKey(), v = e.getValue();
                        if (v != null && isPlayerRef(k, player, id)) holders.add(v);
                        children.add(k);
                        children.add(v);
                    }
                } else if (o instanceof Collection<?> col) {
                    int i = 0;
                    for (Object e : col) {
                        if (i++ >= PEEK) break;
                        children.add(e);
                    }
                } else if (c.getName().startsWith(YSM_PACKAGE)) {
                    for (Class<?> t = c; t != null && t.getName().startsWith(YSM_PACKAGE); t = t.getSuperclass()) {
                        addFieldValues(o, t, children);
                    }
                    for (Object v : children) {
                        if (isPlayerRef(v, player, id)) {
                            holders.add(o);
                            break;
                        }
                    }
                    Candidate found = rigBones(o, children);
                    if (found != null) candidates.add(found);
                }
            } catch (Throwable ignored) {}
            if (dep >= MAX_DEPTH) continue;
            int far = holders.contains(o) ? 0 : steps.getOrDefault(o, CLOSE_STEPS);
            for (Object ch : children) {
                if (ch == null) continue;
                boolean fresh = seen.add(ch);
                if (fresh) {
                    parent.put(ch, o);
                    depth.put(ch, dep + 1);
                }
                boolean near = holders.contains(ch) || far < CLOSE_STEPS;
                if (near && !done.contains(ch) && steps.getOrDefault(ch, CLOSE_STEPS + 1) > (holders.contains(ch) ? 0 : far + 1)) {
                    steps.put(ch, holders.contains(ch) ? 0 : far + 1);
                    close.add(ch);
                } else if (fresh) {
                    queue.add(ch);
                }
            }
        }

        Candidate best = null;
        int bestDistance = Integer.MAX_VALUE;
        candidates.sort(Comparator.comparing(cand -> !cand.complete()));
        for (Candidate cand : candidates) {
            if (!cand.complete() && best != null && best.complete() && bestDistance <= 1) continue;
            int d = distanceToPlayer(parent, cand.owner(), holders, player);
            if (d < bestDistance) {
                bestDistance = d;
                best = cand;
            }
        }
        Rig rig = null;
        if (best != null && bestDistance != Integer.MAX_VALUE) {
            Slot[] slots = new Slot[5];
            int found = 0;
            for (int i = 0; i < 5; i++) {
                slots[i] = slotOf(best.bones()[i]);
                if (slots[i] != null) found++;
            }
            if (found > 0) {
                List<Slot> still = new ArrayList<>();
                for (int i = 5; i < best.bones().length; i++) {
                    Slot s = slotOf(best.bones()[i]);
                    if (s != null && s.rest() != null) still.add(s);
                }
                rig = new Rig(slots, frameOf(best.bones()), still.toArray(new Slot[0]));
            }
        }
        if (rig != null) RIGS.put(id, rig);
        else RIGS.remove(id);
        if (log) {
            RagdollModelCompatCommon.LOG.info("YSM bone search for {}: {} candidates={} objects={} ms={}", name,
                    rig != null ? "found" : "NOT found", candidates.size(), nodes, (System.nanoTime() - t0) / 1_000_000L);
        }
    }

    private static void addFieldValues(Object o, Class<?> t, List<Object> out) {
        for (Field f : declared(t)) {
            if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive() || !f.trySetAccessible()) continue;
            try {
                Object v = f.get(o);
                if (v != null) out.add(v);
            } catch (Throwable ignored) {}
        }
    }

    private static boolean isPlayerRef(Object v, Player player, UUID id) {
        if (v == null) return false;
        if (v == player || id.equals(v)) return true;
        return v instanceof Reference<?> r && r.get() == player;
    }

    private static Candidate rigBones(Object owner, List<Object> fieldValues) {
        for (Object held : fieldValues) {
            Collection<?> elements;
            if (held instanceof Map<?, ?> m) elements = m.values();
            else if (held instanceof Collection<?> col) elements = col;
            else continue;
            int size;
            try {
                size = elements.size();
            } catch (Throwable t) {
                continue;
            }
            if (size < 6 || size > 4096) continue;
            Map<String, Object> byName = new LinkedHashMap<>();
            boolean allBones = true;
            try {
                for (Object e : elements) {
                    if (e == null || !isBoneShaped(e.getClass())) {
                        allBones = false;
                        break;
                    }
                    String n = boneName(e);
                    if (n != null) byName.putIfAbsent(n.toLowerCase(Locale.ROOT), e);
                }
            } catch (Throwable t) {
                continue;
            }
            if (!allBones) continue;
            Set<String> stillNames = STILL_NAMES;
            boolean complete = true;
            Object[] roles = roles(byName, ROLE_NAMES[0]);
            if (roles == null) {
                Map<String, Object> loose = new LinkedHashMap<>();
                for (Map.Entry<String, Object> e : byName.entrySet()) loose.putIfAbsent(plain(e.getKey()), e.getValue());
                for (int i = 0; i < ROLE_NAMES.length && roles == null; i++) {
                    roles = roles(loose, ROLE_NAMES[i]);
                    if (i == ROLE_NAMES.length - 1) stillNames = STILL_INITIALS;
                }
                if (roles == null) {
                    roles = withoutLegs(loose);
                    complete = false;
                    stillNames = STILL_NAMES;
                }
                if (roles != null) byName = loose;
            }
            if (roles != null) {
                List<Object> out = new ArrayList<>(Arrays.asList(roles));
                for (Map.Entry<String, Object> e : byName.entrySet()) {
                    if (stillNames.contains(e.getKey()) && e.getValue() != roles[0]) out.add(e.getValue());
                }
                return new Candidate(owner, out.toArray(), complete);
            }
        }
        return null;
    }

    private static Object[] withoutLegs(Map<String, Object> byName) {
        for (int i = 0; i < 2; i++) {
            Object[] upper = roles(byName, Arrays.copyOf(ROLE_NAMES[i], 3));
            if (upper == null) continue;
            Object[] thighs = roles(byName, THIGHS);
            return new Object[]{upper[0], upper[1], upper[2], thighs == null ? null : thighs[0], thighs == null ? null : thighs[1]};
        }
        return null;
    }

    private static Object[] roles(Map<String, Object> byName, String[][] names) {
        Object[] out = new Object[names.length];
        for (int i = 0; i < names.length; i++) {
            for (int k = 0; k < names[i].length && out[i] == null; k++) out[i] = byName.get(names[i][k]);
            if (out[i] == null) return null;
        }
        return out;
    }

    private static String plain(String name) {
        String bare = name.replaceAll("[-_. ]", "");
        return bare.isEmpty() ? name : bare;
    }

    private static int distanceToPlayer(Map<Object, Object> parent, Object owner, Set<Object> holders, Player player) {
        int best = Integer.MAX_VALUE;
        Object at = owner;
        for (int step = 0; at != null && step <= CHAIN; step++) {
            if (at == player) {
                best = step;
                break;
            }
            at = parent.get(at);
        }
        for (Object h : holders) {
            Map<Object, Integer> up = new IdentityHashMap<>();
            Object a = h;
            for (int step = 0; a != null && step <= CHAIN; step++) {
                up.putIfAbsent(a, step);
                a = parent.get(a);
            }
            Object b = owner;
            for (int step = 0; b != null && step <= CHAIN; step++) {
                Integer other = up.get(b);
                if (other != null) {
                    best = Math.min(best, other + step);
                    break;
                }
                b = parent.get(b);
            }
        }
        return best;
    }

    private static boolean isBoneShaped(Class<?> c) {
        return BONE_SHAPED.computeIfAbsent(c, YsmPoser::computeBoneShaped);
    }

    private static boolean computeBoneShaped(Class<?> c) {
        if (!c.getName().startsWith(YSM_PACKAGE)) return false;
        int strings = 0, floats = 0, ints = 0, vectors = 0, arrays = 0;
        for (Class<?> t = c; t != null && t.getName().startsWith(YSM_PACKAGE); t = t.getSuperclass()) {
            for (Field f : declared(t)) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> ft = f.getType();
                if (ft == String.class) strings++;
                else if (ft == float.class) floats++;
                else if (ft == int.class) ints++;
                else if (ft == Vector3f.class) vectors++;
                else if (ft == float[].class) arrays++;
            }
        }
        return strings == 1 && floats >= 3 && ints >= 2 && vectors >= 1 && arrays >= 1;
    }

    private static String boneName(Object bone) {
        for (Class<?> t = bone.getClass(); t != null && t.getName().startsWith(YSM_PACKAGE); t = t.getSuperclass()) {
            for (Field f : declared(t)) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType() != String.class || !f.trySetAccessible()) continue;
                try {
                    if (f.get(bone) instanceof String s) return s;
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    private static Slot slotOf(Object bone) {
        if (bone == null) return null;
        Field arrayField = null;
        float[] array = null;
        List<Integer> ints = new ArrayList<>();
        for (Class<?> t = bone.getClass(); t != null && t.getName().startsWith(YSM_PACKAGE); t = t.getSuperclass()) {
            for (Field f : declared(t)) {
                if (Modifier.isStatic(f.getModifiers()) || !f.trySetAccessible()) continue;
                try {
                    if (f.getType() == float[].class) {
                        if (f.get(bone) instanceof float[] a && a.length >= 12 && a.length % 12 == 0
                                && (array == null || a.length > array.length)) {
                            array = a;
                            arrayField = f;
                        }
                    } else if (f.getType() == int.class) {
                        ints.add(f.getInt(bone));
                    }
                } catch (Throwable ignored) {}
            }
        }
        if (array == null) return null;
        List<Integer> starts = new ArrayList<>();
        for (int v : ints) {
            if (v >= 0 && v % 12 == 0 && v + 12 <= array.length) starts.add(v);
        }
        for (int v : ints) {
            if (v >= 0 && (v + 1) * 12 <= array.length) starts.add(v * 12);
        }
        Integer chosen = null;
        for (int at : starts) {
            if (near1(array[at + 6]) && near1(array[at + 7]) && near1(array[at + 8])) {
                chosen = at;
                break;
            }
        }
        if (chosen == null && !starts.isEmpty()) chosen = starts.get(0);
        return chosen == null ? null : new Slot(bone, arrayField, array, chosen, restOf(bone));
    }

    private static void put(int i, Slot s, float x, float y, float z, boolean noShift) {
        if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)) return;
        float[] a = s.array();
        int at = s.at();
        System.arraycopy(a, at, base[i], 0, 6);
        a[at] = x;
        a[at + 1] = y;
        a[at + 2] = z;
        if (noShift) a[at + 3] = a[at + 4] = a[at + 5] = 0.0f;
        System.arraycopy(a, at, wrote[i], 0, 6);
        touched[i] = true;
    }

    private static float[] restOf(Object bone) {
        float[] found = null;
        try {
            for (Class<?> t = bone.getClass(); t != null && t.getName().startsWith(YSM_PACKAGE); t = t.getSuperclass()) {
                for (Field f : declared(t)) {
                    if (Modifier.isStatic(f.getModifiers()) || f.getType() != Vector3f.class || !f.trySetAccessible()) continue;
                    if (found != null) return null;
                    if (!(f.get(bone) instanceof Vector3f v) || !v.isFinite()) return null;
                    if (Math.abs(v.x) > 6.3f || Math.abs(v.y) > 6.3f || Math.abs(v.z) > 6.3f) return null;
                    found = new float[]{v.x, v.y, v.z};
                }
            }
        } catch (Throwable ignored) {
            return null;
        }
        return found;
    }

    private static boolean near1(float v) {
        return Math.abs(v - 1.0f) < 0.5f;
    }

    private static Field[] declared(Class<?> type) {
        try {
            return type.getDeclaredFields();
        } catch (Throwable t) {
            return new Field[0];
        }
    }

    private static final class PosingBuffer extends MultiBufferSource.BufferSource {
        private static final ByteBufferBuilder UNUSED = new ByteBufferBuilder(256);
        private final MultiBufferSource delegate;

        PosingBuffer(MultiBufferSource delegate) {
            super(UNUSED, new LinkedHashMap<>());
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            pose();
            return delegate.getBuffer(type);
        }

        @Override
        public void endBatch() {
            if (delegate instanceof MultiBufferSource.BufferSource s) s.endBatch();
        }

        @Override
        public void endLastBatch() {
            if (delegate instanceof MultiBufferSource.BufferSource s) s.endLastBatch();
        }

        @Override
        public void endBatch(RenderType type) {
            if (delegate instanceof MultiBufferSource.BufferSource s) s.endBatch(type);
        }
    }
}
