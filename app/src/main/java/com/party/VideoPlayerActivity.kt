package com.party

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory
import com.google.android.exoplayer2.source.MediaSourceFactory
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.upstream.DefaultHttpDataSourceFactory
import com.google.android.exoplayer2.util.Util
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.party.utils.ToastUtils
import com.party.databinding.ActivityVideoPlayerBinding
import okhttp3.*
import org.json.JSONObject
import tech.gusavila92.websocketclient.WebSocketClient
import java.lang.Exception
import java.net.URI

class VideoPlayerActivity : Activity() {

    private lateinit var exoPlayer: SimpleExoPlayer
    private lateinit var mediaDataSourceFactory: DataSource.Factory
    private lateinit var binding : ActivityVideoPlayerBinding
    private lateinit var webSocketClient: WebSocketClient
    private var context: Context? = null
    private lateinit var url:String
    var  toleranceLevel:Long=5
    var timeSet:Long=0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        context = this
    }




    private fun createWebSocketClient() {
        val coinbaseUri: URI? = URI(WEB_SOCKET_URL)

        webSocketClient = object : WebSocketClient(coinbaseUri) {
            override fun onOpen() {
                Log.i("WebSocket", "Session is starting")
                println("onOpen")
                val objects = JsonObject()
                objects.addProperty("userId", 12345)
                objects.addProperty("channelId", "channel 1")
                objects.addProperty("action", "connect")
                if (webSocketClient != null)
                    webSocketClient!!.send(Gson().toJson(objects).toString())
            }

            override fun onTextReceived(s: String) {
                Log.i("WebSocket", "Message received")
                println("Message received")
                val handler = Handler(Looper.getMainLooper())
                handler.post {
                    try {
                           if (!s.equals("connected to webSocket Server")){
                               val jObjError=JSONObject(s)
                               when(jObjError.get("cmd").toString()){
                                   "connect"->{

                                       initializePlayer(jObjError.get("playbackUrl").toString())
                                       timeSet = jObjError.getDouble("currentPosition").toLong()*1000

                                       //exoPlayer.seekTo(jObjError.getLong("currentPosition").toLong()*1000)
                                       exoPlayer.setPlayWhenReady(true)
                                   }
                                   "start"->{
                                       exoPlayer.seekTo(timeSet)
                                       exoPlayer.setPlayWhenReady(true)
                                   }
                                   "heartbeat"->{
                                       timeSet=    jObjError.getDouble("currentPosition").toLong()*1000
                                       System.out.println("Current Posstion $jObjError.getDouble(\"currentPosition\").toLong()")


                                       setPlayerPosition(timeSet)

                                   }
                                   "pause"->{
                                       pausePlayer(jObjError.getDouble("currentPosition").toLong()*1000)

                                   }
                                   "resume"->{
                                       // releasePlayer()
                                       resumePlayer(jObjError.getDouble("currentPosition").toLong()*1000)

                                   }
                                   "disconnect"->{
                                       resetPlayer(jObjError.getDouble("currentPosition").toLong()*1000)
                                   }

                               }
                           }


                    } catch (e: Exception) {
                        e.printStackTrace()
                        System.out.println("Exception$e")
                    }
                }
            }

            override fun onBinaryReceived(data: ByteArray) {
                println("onBinaryReceived")
            }

            override fun onPingReceived(data: ByteArray) {
                println("onPingReceived")
            }

            override fun onPongReceived(data: ByteArray) {
                println("onPongReceived")
            }

            override fun onException(e: Exception) {
                val handler = Handler(Looper.getMainLooper())
                handler.post {
                    ToastUtils.showToastShort(
                        context,
                        context!!.getString(R.string.socket_not_connected_please_try_again)
                    )
                }
                println("onException")
                e.printStackTrace()
                println(e.message)
            }

            override fun onCloseReceived() {
                Log.i("WebSocket", "Closed ")
                println("onCloseReceived")
            }
        }
        webSocketClient.setConnectTimeout(1000)
        webSocketClient.setReadTimeout(60000)
        webSocketClient.enableAutomaticReconnection(1000)
        webSocketClient.connect()
    }
    private fun pausePlayer(position:Long) {
        exoPlayer.setPlayWhenReady(false)
        exoPlayer.getPlaybackState()
        exoPlayer.seekTo(position)
    }
    private fun resumePlayer(position:Long) {
        exoPlayer.setPlayWhenReady(true)
        exoPlayer.getPlaybackState()
        exoPlayer.seekTo(position)
    }

    private fun resetPlayer(position:Long) {
        exoPlayer.setPlayWhenReady(false);
        exoPlayer.seekTo(position)

    }
    fun setPlayerPosition(pos:Long) {
       try {


        runOnUiThread(){
            Log.e( "Video Player","player time " + Math.abs(exoPlayer.currentPosition).toString()   + " Heartbeat " + pos)

            Log.e("current lag ", Math.abs(exoPlayer.currentPosition - pos).toString() + " sec");
            System.out.println("Pos $pos")

            if (Math.abs(exoPlayer.currentPosition - pos) > toleranceLevel*1000) {

                exoPlayer.seekTo(pos)
                System.out.println("MiliSecond Pos $pos")


            }
        }
       }catch (e:Exception){
           e.printStackTrace()
           System.out.println("seek Exception $e")
       }
    }
    private fun initializePlayer(url:String) {

        mediaDataSourceFactory = DefaultDataSourceFactory(this, Util.getUserAgent(this, "mediaPlayerSample"))
        val userAgent = Util.getUserAgent(this, getString(R.string.app_name))
      //  val mediaSource = ProgressiveMediaSource.Factory(mediaDataSourceFactory).createMediaSource(MediaItem.fromUri(Uri.parse(url)))
        val mediaSource = HlsMediaSource.Factory(DefaultHttpDataSourceFactory(userAgent)).createMediaSource(MediaItem.fromUri(Uri.parse(url)))
        val mediaSourceFactory: MediaSourceFactory = DefaultMediaSourceFactory(mediaDataSourceFactory)

        exoPlayer = SimpleExoPlayer.Builder(this)
                .setMediaSourceFactory(mediaSourceFactory)
                .build()

        exoPlayer.addMediaSource(mediaSource)
        exoPlayer.seekTo(timeSet)
        exoPlayer.playWhenReady = true

        binding.playerView.setShutterBackgroundColor(Color.TRANSPARENT)
        binding.playerView.player = exoPlayer
        binding.playerView.requestFocus()
    }

    private fun releasePlayer() {
        exoPlayer.release()
    }

    public override fun onStart() {
        super.onStart()
        createWebSocketClient()
    }

    public override fun onResume() {
        super.onResume()

    }

    public override fun onPause() {
        super.onPause()

        if (Util.SDK_INT <= 23)
            releasePlayer()
    }

    public override fun onStop() {
        super.onStop()
        if (webSocketClient != null) {
            webSocketClient!!.close();
        }
        if (Util.SDK_INT > 23)
            releasePlayer()
    }
    companion object {
        const val WEB_SOCKET_URL = "ws://65.0.103.174:8000/"
        private const val NORMAL_CLOSURE_STATUS = 1000
    }

}