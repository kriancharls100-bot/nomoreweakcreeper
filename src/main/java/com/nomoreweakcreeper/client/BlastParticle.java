package com.nomoreweakcreeper.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nomoreweakcreeper.ModRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.function.Supplier;

public class BlastParticle extends TextureSheetParticle {
    public enum Kind {
        FLASH(ModRegistry.FLASH::get,false), FIREBALL(ModRegistry.FIREBALL::get,false),
        SMOKE(ModRegistry.SMOKE::get,false), DUST(ModRegistry.DUST::get,false),
        EMBER(ModRegistry.EMBER::get,false), SHOCKWAVE(ModRegistry.SHOCKWAVE::get,true),
        SCORCH(ModRegistry.SCORCH::get,true), SHIMMER(ModRegistry.SHIMMER::get,false);
        final Supplier<SimpleParticleType> type; final boolean flat;
        Kind(Supplier<SimpleParticleType> type,boolean flat){this.type=type;this.flat=flat;}
    }
    private final Kind kind;
    private float startSize=1,endSize=1,maxAlpha=1;
    BlastParticle(ClientLevel level,double x,double y,double z,double vx,double vy,double vz,Kind kind,SpriteSet sprites){
        super(level,x,y,z);this.kind=kind;xd=vx;yd=vy;zd=vz;hasPhysics=false;lifetime=20;pickSprite(sprites);
        if(!kind.flat&&kind!=Kind.FLASH)roll=oRoll=random.nextFloat()*Mth.TWO_PI;
    }
    void setup(float startSize,float endSize,int lifetime,float alpha){
        this.startSize=startSize;this.endSize=endSize;this.lifetime=Math.max(1,lifetime);
        maxAlpha=Mth.clamp(alpha,0,1);quadSize=startSize;update(0);
    }
    @Override public void tick(){
        xo=x;yo=y;zo=z;oRoll=roll;if(++age>=lifetime){remove();return;}
        move(xd,yd,zd);
        float drag=switch(kind){case FIREBALL->.80F;case DUST->.90F;case EMBER->.96F;default->.93F;};
        xd*=drag;yd*=drag;zd*=drag;
        if(kind==Kind.SMOKE){yd+=.006;roll+=.008F;}
        else if(kind==Kind.EMBER)yd-=.02;
        else if(kind==Kind.FIREBALL)yd+=.008;
        else if(kind==Kind.SHIMMER){yd+=.008;xd+=Math.sin(age*.9)*.01;}
        update(age/(float)lifetime);
    }
    private void update(float t){
        float ease=1-(1-t)*(1-t)*(1-t);quadSize=Mth.lerp(ease,startSize,endSize);
        float fadeIn=kind==Kind.SMOKE?Math.min(1,t*6):1;
        alpha=maxAlpha*fadeIn*(kind==Kind.SCORCH?Math.min(1,(1-t)*4):1-t*t);
        switch(kind){
            case FIREBALL -> {if(t<.15F)setColor(1,1,.92F-t*2);else if(t<.45F)setColor(1,.85F-(t-.15F)*1.5F,.2F-(t-.15F)*.5F);else setColor(1-(t-.45F)*1.3F,.4F-(t-.45F)*.55F,.05F);}
            case SMOKE -> {float shade=.12F+t*.28F;setColor(shade,shade,shade);}
            case DUST -> setColor(.62F,.53F,.40F);
            case EMBER -> setColor(1,.75F-t*.55F,.15F);
            default -> setColor(1,1,1);
        }
    }
    @Override public void render(VertexConsumer buffer,Camera camera,float partialTick){
        if(!kind.flat){super.render(buffer,camera,partialTick);return;}
        Vec3 eye=camera.getPosition();
        float px=(float)(Mth.lerp(partialTick,xo,x)-eye.x()),py=(float)(Mth.lerp(partialTick,yo,y)-eye.y()),pz=(float)(Mth.lerp(partialTick,zo,z)-eye.z());
        float s=getQuadSize(partialTick);int light=getLightColor(partialTick);
        vertex(buffer,px-s,py,pz-s,getU0(),getV0(),light);vertex(buffer,px-s,py,pz+s,getU0(),getV1(),light);
        vertex(buffer,px+s,py,pz+s,getU1(),getV1(),light);vertex(buffer,px+s,py,pz-s,getU1(),getV0(),light);
        vertex(buffer,px+s,py,pz-s,getU1(),getV0(),light);vertex(buffer,px+s,py,pz+s,getU1(),getV1(),light);
        vertex(buffer,px-s,py,pz+s,getU0(),getV1(),light);vertex(buffer,px-s,py,pz-s,getU0(),getV0(),light);
    }
    private void vertex(VertexConsumer buffer,float vx,float vy,float vz,float u,float v,int light){
        buffer.addVertex(vx,vy,vz).setUv(u,v).setColor(rCol,gCol,bCol,alpha).setLight(light);
    }
    @Override protected int getLightColor(float partialTick){
        return switch(kind){case FLASH,FIREBALL,EMBER,SHOCKWAVE->0xF000F0;default->super.getLightColor(partialTick);};
    }
    @Override public AABB getRenderBoundingBox(float partialTicks){
        double s=Math.max(1,quadSize)*1.5;return new AABB(x-s,y-s,z-s,x+s,y+s,z+s);
    }
    @Override public ParticleRenderType getRenderType(){return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;}
}
