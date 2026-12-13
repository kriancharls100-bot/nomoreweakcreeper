package com.nomoreweakcreeper.client;

import com.nomoreweakcreeper.BlastPayload;
import com.nomoreweakcreeper.ModRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Client-side staged animation: flash, fireball, shockwave, debris, smoke, aftermath. */
public final class BlastEffects {
    private static final int MAX_ACTIVE = 8;
    private static final List<Active> ACTIVE = new ArrayList<>();
    private static float flash, previousFlash, shake;
    private static ClientLevel lastLevel;
    private static final class Active {
        final BlastPayload blast;
        int age;
        Active(BlastPayload blast) { this.blast = blast; }
    }
    public static void start(BlastPayload blast) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (mc.level != lastLevel) { ACTIVE.clear(); lastLevel = mc.level; }
        if (ACTIVE.size() >= MAX_ACTIVE) ACTIVE.remove(0);
        ACTIVE.add(new Active(blast));
        double distance = Math.sqrt(mc.player.distanceToSqr(blast.x(), blast.y(), blast.z()));
        float near = (float) Mth.clamp(1.0 - distance / (blast.radius() * 7), 0, 1);
        flash = Math.max(flash, near * near);
        previousFlash = flash;
        shake = Math.max(shake, near);
        playSounds(mc, blast, distance);
    }
    private static void playSounds(Minecraft mc, BlastPayload blast, double distance) {
        float volume = ClientConfig.VOLUME.get().floatValue() * (float) Mth.clamp(1.0 - distance / 200.0, 0.0, 1.0);
        if (volume <= 0.01F) return;
        float pitch = blast.charged() ? 0.82F : 0.95F + mc.level.random.nextFloat() * 0.1F;
        int travel = (int) (distance / 17);
        if (distance < blast.radius() * 6) sound(mc, blast, ModRegistry.BLAST.get(), volume, pitch, travel);
        else sound(mc, blast, ModRegistry.BLAST_FAR.get(), volume, pitch, travel);
        sound(mc, blast, ModRegistry.RUMBLE.get(), volume * 0.9F, pitch, travel + 4);
        sound(mc, blast, ModRegistry.DEBRIS.get(), volume * 0.7F, 1.0F, travel + 14);
        sound(mc, blast, ModRegistry.AFTERSHOCK.get(), volume * 0.45F, pitch, travel + 50);
    }
    private static void sound(Minecraft mc, BlastPayload b, SoundEvent event, float volume, float pitch, int delay) {
        SimpleSoundInstance instance = new SimpleSoundInstance(event.getLocation(), SoundSource.HOSTILE,
                volume, pitch, SoundInstance.createUnseededRandom(), false, 0,
                SoundInstance.Attenuation.NONE, b.x(), b.y(), b.z(), false);
        if (delay > 0) mc.getSoundManager().playDelayed(instance, delay);
        else mc.getSoundManager().play(instance);
    }
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level != lastLevel) { clear(); return; }
        if (mc.isPaused()) { previousFlash = flash; return; }
        previousFlash = flash;
        flash = Math.max(0, flash - 0.18F);
        shake *= 0.88F;
        if (shake < 0.01F) shake = 0;
        double quality = mc.options.particles().get() == ParticleStatus.ALL ? 1.0
                : mc.options.particles().get() == ParticleStatus.DECREASED ? 0.55 : 0.25;
        quality /= Math.sqrt(Math.max(1, ACTIVE.size()));
        for (Iterator<Active> it = ACTIVE.iterator(); it.hasNext();) {
            Active active = it.next();
            animate(mc, active, quality);
            if (++active.age > Math.max(60, active.blast.aftermathTicks())) it.remove();
        }
    }
    private static void animate(Minecraft mc, Active active, double quality) {
        BlastPayload b = active.blast;
        ClientLevel level = mc.level;
        RandomSource r = level.random;
        int t = active.age;
        float radius = b.radius();
        double smoke = quality * ClientConfig.SMOKE.get();
        double debris = quality * ClientConfig.DEBRIS.get();
        double fire = quality * ClientConfig.FIREBALL.get();
        float ring = ClientConfig.SHOCKWAVE.get().floatValue();
        if (t == 0) {
            emit(BlastParticle.Kind.FLASH, b.x(), b.y()+1, b.z(), 0,0,0, radius*.6F, radius*1.3F, 5, 1);
            if (ring > 0) {
                emit(BlastParticle.Kind.SHOCKWAVE,b.x(),b.y()+.4,b.z(),0,0,0,1,radius*2.4F,16,.75F*ring);
                emit(BlastParticle.Kind.SHOCKWAVE,b.x(),b.y()+1.6,b.z(),0,0,0,.5F,radius*1.6F,13,.4F*ring);
            }
            for (int i=0;i<10*quality;i++)
                emit(BlastParticle.Kind.SHIMMER,b.x()+spread(r,radius*.5),b.y()+1+r.nextDouble()*2,
                        b.z()+spread(r,radius*.5),0,.08,0,radius*.2F,radius*.35F,30,.18F);
        }
        if (t <= 4) for (int i=0,n=count(18*fire,r);i<n;i++) {
            double[] d=direction(r); double speed=radius*(.02+r.nextDouble()*.075);
            emit(BlastParticle.Kind.FIREBALL,b.x(),b.y()+.8,b.z(),d[0]*speed,Math.abs(d[1])*speed*.8,d[2]*speed,
                    radius*.08F,radius*(.2F+r.nextFloat()*.18F),10+t*2+r.nextInt(10),.95F);
        }
        if (t <= 1) {
            for (int i=0,n=count(45*debris,r);i<n&&!b.debris().isEmpty();i++) {
                BlockState state=Block.stateById(b.debris().get(r.nextInt(b.debris().size())));
                if (state.isAir()) continue;
                double[] d=direction(r); double speed=.3+r.nextDouble()*radius*.08;
                Particle p=mc.particleEngine.createParticle(new BlockParticleOption(ParticleTypes.BLOCK,state),b.x(),b.y()+.5,b.z(),0,0,0);
                if(p!=null){p.setParticleSpeed(d[0]*speed,.2+Math.abs(d[1])*speed,d[2]*speed);p.scale(1.2F+r.nextFloat()*1.6F);p.setLifetime(25+r.nextInt(30));}
            }
            for(int i=0,n=count(25*debris,r);i<n;i++){
                double[] d=direction(r);double speed=.4+r.nextDouble()*radius*.07;
                emit(BlastParticle.Kind.EMBER,b.x(),b.y()+.8,b.z(),d[0]*speed,Math.abs(d[1])*speed+.2,d[2]*speed,.18F,.05F,25+r.nextInt(25),1);
            }
        }
        if(t>=1&&t<=12){
            double front=radius*1.7*(1-Math.pow(1-t/14.0,3));
            for(int i=0,n=count(10*smoke,r);i<n;i++){
                double angle=r.nextDouble()*Mth.TWO_PI;double x=b.x()+Math.cos(angle)*front;double z=b.z()+Math.sin(angle)*front;
                emit(BlastParticle.Kind.DUST,x,ground(level,x,b.y(),z)+.6,z,Math.cos(angle)*.25,.04,Math.sin(angle)*.25,.8F,2.2F+r.nextFloat(),30+r.nextInt(20),.65F);
            }
        }
        if(t==2) for(int i=0,n=count(14*quality,r);i<n;i++){
            double x=b.x()+spread(r,radius*.6),z=b.z()+spread(r,radius*.6),y=ground(level,x,b.y(),z)+.03;
            float size=1+r.nextFloat()*radius*.2F;
            emit(BlastParticle.Kind.SCORCH,x,y,z,0,0,0,size,size,b.aftermathTicks(),.8F);
        }
        if(t>=3&&t<=36) for(int i=0,n=count(3.5*smoke,r);i<n;i++)
            emit(BlastParticle.Kind.SMOKE,b.x()+spread(r,radius*.45),b.y()+r.nextDouble()*radius*.3,
                    b.z()+spread(r,radius*.45),spread(r,.12),.08+r.nextDouble()*.18,spread(r,.12),
                    radius*.14F,radius*(.3F+r.nextFloat()*.2F),60+r.nextInt(50),.85F);
        if(t>36&&t<b.aftermathTicks()&&t%3==0){
            double fade=1-t/(double)b.aftermathTicks();
            for(int i=0,n=count(2.5*smoke*fade,r);i<n;i++){
                double x=b.x()+spread(r,radius*.7),z=b.z()+spread(r,radius*.7);
                emit(BlastParticle.Kind.SMOKE,x,ground(level,x,b.y(),z)+.3,z,0,.04,0,.5F,2,50+r.nextInt(30),.5F);
            }
            if(r.nextDouble()<debris*fade) emit(BlastParticle.Kind.EMBER,b.x()+spread(r,radius*.6),b.y()+1,
                    b.z()+spread(r,radius*.6),spread(r,.05),.25,spread(r,.05),.12F,.04F,30,1);
        }
    }
    private static void emit(BlastParticle.Kind kind,double x,double y,double z,double vx,double vy,double vz,
                             float startSize,float endSize,int lifetime,float alpha){
        Particle p=Minecraft.getInstance().particleEngine.createParticle(kind.type.get(),x,y,z,vx,vy,vz);
        if(p instanceof BlastParticle blast) blast.setup(startSize,endSize,lifetime,alpha);
    }
    private static int count(double wanted,RandomSource r){int whole=(int)wanted;return r.nextDouble()<wanted-whole?whole+1:whole;}
    private static double spread(RandomSource r,double amount){return (r.nextDouble()*2-1)*amount;}
    private static double[] direction(RandomSource r){
        double angle=r.nextDouble()*Mth.TWO_PI,up=r.nextDouble()*2-1,flat=Math.sqrt(1-up*up);
        return new double[]{Math.cos(angle)*flat,up,Math.sin(angle)*flat};
    }
    private static double ground(ClientLevel level,double x,double y,double z){
        BlockPos.MutableBlockPos pos=BlockPos.containing(x,y+5,z).mutable();
        for(int i=0;i<20;i++,pos.move(0,-1,0)) if(level.getBlockState(pos).blocksMotion()) return pos.getY()+1;
        return y;
    }
    static void renderFlash(GuiGraphics graphics,DeltaTracker delta){
        float strength=Mth.lerp(delta.getGameTimeDeltaPartialTick(false),previousFlash,flash)*ClientConfig.FLASH.get().floatValue();
        int alpha=(int)(Mth.clamp(strength,0,1)*220);
        if(alpha>3) graphics.fill(0,0,graphics.guiWidth(),graphics.guiHeight(),alpha<<24|0xFFF1D0);
    }
    static void shake(ViewportEvent.ComputeCameraAngles event){
        Minecraft mc=Minecraft.getInstance();if(shake<=0||mc.player==null||mc.isPaused())return;
        double time=mc.player.tickCount+event.getPartialTick();float amount=shake*ClientConfig.SHAKE.get().floatValue()*3.5F;
        event.setPitch(event.getPitch()+(float)Math.sin(time*2.3)*amount);
        event.setYaw(event.getYaw()+(float)Math.sin(time*1.7)*amount*.6F);
        event.setRoll(event.getRoll()+(float)Math.sin(time*2.9)*amount*.5F);
    }
    static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    private static void clear(){ACTIVE.clear();flash=previousFlash=shake=0;lastLevel=null;}
    private BlastEffects(){}
}
