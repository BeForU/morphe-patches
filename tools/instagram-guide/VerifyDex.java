import java.io.File;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore;

/** Checks the patched methods and compares every other method in their classes. */
public class VerifyDex {
    static Map<String, ClassDef> load(File file, Set<String> types) throws Exception {
        var result = new HashMap<String, ClassDef>();
        var container = DexFileFactory.loadDexContainer(file, Opcodes.getDefault());
        for (var entry : container.getDexEntryNames())
            for (var cls : container.getEntry(entry).getDexFile().getClasses())
                if (types.contains(cls.getType())) result.put(cls.getType(), cls);
        return result;
    }
    static byte[] unchanged(ClassDef cls, Set<String> changed) throws Exception {
        var methods = new ArrayList<Method>();
        for (var method : cls.getMethods())
            if (!changed.contains(method.getName())) methods.add(method);
        var filtered = new ImmutableClassDef(cls.getType(), cls.getAccessFlags(), cls.getSuperclass(),
            cls.getInterfaces(), cls.getSourceFile(), cls.getAnnotations(), cls.getFields(), methods);
        var pool = new DexPool(Opcodes.getDefault());
        pool.internClass(filtered);
        var store = new MemoryDataStore();
        pool.writeTo(store);
        return store.getData();
    }
    public static void main(String[] args) throws Exception {
        var targets = switch (args[2]) {
            case "452.1.0.53.64" -> Map.of(
                "LX/02Yd;", Set.of("A09", "A04"), "LX/04QD;", Set.of("GwE"), "LX/0AIa;", Set.of("onClick"));
            case "458.0.0.58.163" -> Map.of(
                "LX/089i;", Set.of("A09", "A04"), "LX/09WN;", Set.of("H9d"), "LX/0Fzw;", Set.of("onClick"));
            default -> throw new IllegalArgumentException("Unknown Instagram version: " + args[2]);
        };
        var original = load(new File(args[0]), targets.keySet());
        var patched = load(new File(args[1]), targets.keySet());
        if (original.size() != targets.size() || patched.size() != targets.size())
            throw new AssertionError("Missing classes");
        int verified = 0;
        for (var type : targets.keySet()) {
            var changed = targets.get(type);
            if (!Arrays.equals(unchanged(original.get(type), changed), unchanged(patched.get(type), changed)))
                throw new AssertionError("Unrelated methods or class metadata changed: " + type);
            for (var method : patched.get(type).getMethods()) {
                if (!changed.contains(method.getName())) continue;
                var instructions = method.getImplementation().getInstructions().iterator();
                var first = instructions.next();
                if (method.getName().equals("A09")) {
                    if (first.getOpcode() != Opcode.CONST_4 ||
                        ((NarrowLiteralInstruction) first).getNarrowLiteral() != 1 ||
                        ((OneRegisterInstruction) first).getRegisterA() != 0)
                        throw new AssertionError("Expected true in v0");
                    var second = instructions.next();
                    if (second.getOpcode() != Opcode.RETURN ||
                        ((OneRegisterInstruction) second).getRegisterA() != 0)
                        throw new AssertionError("Expected return v0");
                } else if (first.getOpcode() != Opcode.RETURN_VOID) {
                    throw new AssertionError("Expected animation no-op: " + method);
                }
                System.out.println("VERIFIED: " + method);
                verified++;
            }
            System.out.println("UNCHANGED: all other methods and class metadata in " + type);
        }
        if (verified != 4) throw new AssertionError("Expected exactly four patched methods");
    }
}
