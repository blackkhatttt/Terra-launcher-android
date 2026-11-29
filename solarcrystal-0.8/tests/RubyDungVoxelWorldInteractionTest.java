import com.universe.solarcrystal.RubyDungBlockWorld;
import com.universe.solarcrystal.RubyDungRayPicker;
import com.universe.solarcrystal.RubyDungVoxelBlockWorldFactory;
import com.universe.solarcrystal.RubyDungVoxelMeshData;
import com.universe.solarcrystal.RubyDungVoxelMesher;

public final class RubyDungVoxelWorldInteractionTest {
    public static void main(String[] args) {
        RubyDungBlockWorld original = new RubyDungVoxelBlockWorldFactory().createTestWorld();
        int originalBlocks = original.size();
        RubyDungVoxelMesher.Mesh originalMesh = RubyDungVoxelMesher.build(original);
        RubyDungVoxelMeshData originalGpu = RubyDungVoxelMeshData.from(originalMesh);
        if (originalBlocks < 225 || originalGpu.indexCount() != originalMesh.indexCount())
            throw new AssertionError("Generated terrain or GPU mesh is invalid");

        RubyDungBlockWorld added = original.withBlock(
            new RubyDungBlockWorld.Block(100, 20, 100, "stone"));
        if (added.size() != originalBlocks + 1 || original.size() != originalBlocks)
            throw new AssertionError("Block placement must preserve immutable source world");
        RubyDungVoxelMesher.Mesh addedMesh = RubyDungVoxelMesher.build(added);
        if (addedMesh.faceCount() != originalMesh.faceCount() + 6)
            throw new AssertionError("An isolated placed block must add six exposed faces");

        RubyDungBlockWorld removed = added.withoutBlock(100, 20, 100);
        if (removed.size() != originalBlocks || removed.getBlock(100, 20, 100) != null)
            throw new AssertionError("Block breaking must remove only the selected block");
        RubyDungVoxelMeshData rebuilt = RubyDungVoxelMeshData.from(
            RubyDungVoxelMesher.build(removed));
        if (rebuilt.indexCount() != originalGpu.indexCount())
            throw new AssertionError("Rebuilt mesh must return to original geometry");

        RubyDungBlockWorld.Selection hit = original.pick(
            new RubyDungRayPicker.Vec3(0.5, 20, 0.5),
            new RubyDungRayPicker.Vec3(0, -1, 0), 30);
        if (hit == null || hit.distance < 0 || hit.distance > 30)
            throw new AssertionError("First-person ray must select visible terrain");
        System.out.println("PASS: terrain generation, ray selection, block placement, block removal and mesh rebuild.");
    }
}
