package lab.round

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="ru-rRU-w424dp-h870dp-440dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DecodeTest {
    @Test fun photos() {
        val resources=ApplicationProvider.getApplicationContext<Context>().resources
        fun read()=checkNotNull(BitmapFactory.decodeResource(resources,R.drawable.cafe_menu))
        fun crop(src:Bitmap,k:Int):Bitmap {
            val w=src.width/2
            val h=src.height/2
            return Bitmap.createBitmap(src,(k%2)*w+3,(k/2)*h+3,w-6,h-6)
        }
        fun group(single:Boolean):List<Bitmap> {
            val src=if(single) read() else null
            return List(4) { k ->
                val temp=src?:read()
                val cropped=crop(temp,k)
                if(src==null) temp.recycle()
                cropped
            }.also { src?.recycle() }
        }
        val full=group(false)
        val reused=group(true)
        check(full.indices.all { full[it].sameAs(reused[it]) })
        (full+reused).forEach { it.recycle() }
        fun timed(once:Boolean):Long {
            val start=System.nanoTime()
            group(once).forEach { it.recycle() }
            return (System.nanoTime()-start)/1000000
        }
        val both=mutableListOf<Long>()
        val one=mutableListOf<Long>()
        repeat(7) { k ->
            if(k%2==0){ both.add(timed(false));one.add(timed(true)) }
            else { one.add(timed(true));both.add(timed(false)) }
        }
        println("EXTRA SAME_PIXELS true decode4ms="+both+" median="+both.sorted()[3]+" decode1ms="+one+" median="+one.sorted()[3])
    }
}
