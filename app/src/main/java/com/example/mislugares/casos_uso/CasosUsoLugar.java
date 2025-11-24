package com.example.mislugares.casos_uso;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.mislugares.Aplicacion;
import com.example.mislugares.R;
import com.example.mislugares.datos.LugaresBD;
import com.example.mislugares.modelo.GeoPunto;
import com.example.mislugares.modelo.Lugar;
import com.example.mislugares.presentacion.AdaptadorLugaresBD;
import com.example.mislugares.presentacion.EdicionLugarActivity;
import com.example.mislugares.presentacion.VistaLugarActivity;
import com.example.mislugares.presentacion.VistaLugarFragment;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

public class CasosUsoLugar {

   protected FragmentActivity actividad;
   protected Fragment fragment;
   protected LugaresBD lugares;
   protected AdaptadorLugaresBD adaptador;

   public CasosUsoLugar(FragmentActivity actividad, Fragment fragment,
                        LugaresBD lugares,
                        AdaptadorLugaresBD adaptador) {
      this.actividad = actividad;
      this.fragment = fragment;
      this.lugares = lugares;
      this.adaptador = adaptador;
   }

   // ---------------------------------------------------------------
   // OPERACIONES BÁSICAS
   // ---------------------------------------------------------------

   public void actualizaPosLugar(int pos, Lugar lugar) {
      int id = adaptador.idPosicion(pos);
      guardar(id, lugar);
   }

   public void guardar(int id, Lugar nuevoLugar) {
      lugares.actualiza(id, nuevoLugar);
      adaptador.setCursor(lugares.extraeCursor());
      adaptador.notifyDataSetChanged();
   }

   public void mostrar(int pos) {
      VistaLugarFragment fragmentVista = obtenerFragmentVista();
      if (fragmentVista != null) {
         fragmentVista.pos = pos;
         fragmentVista._id = adaptador.idPosicion(pos);
         fragmentVista.actualizaVistas();
      } else {
         Intent i = new Intent(actividad, VistaLugarActivity.class);
         i.putExtra("pos", pos);
         actividad.startActivity(i);
      }
   }

   public VistaLugarFragment obtenerFragmentVista() {
      FragmentManager manejador = actividad.getSupportFragmentManager();
      return (VistaLugarFragment)
              manejador.findFragmentById(R.id.vista_lugar_fragment);
   }

   public void editar(int pos, int codigoSolicitud) {
      Intent i = new Intent(actividad, EdicionLugarActivity.class);
      i.putExtra("pos", pos);
      if (fragment != null)
         fragment.startActivityForResult(i, codigoSolicitud);
      else actividad.startActivityForResult(i, codigoSolicitud);
   }

   public void borrar(int id) {
      lugares.borrar(id);
      adaptador.setCursor(lugares.extraeCursor());
      adaptador.notifyDataSetChanged();

      FragmentManager manejador = actividad.getSupportFragmentManager();
      if (manejador.findFragmentById(R.id.selector_fragment) == null) {
         actividad.finish();
      } else {
         mostrar(0);
      }
   }

   public void nuevo() {
      int id = lugares.nuevo();
      GeoPunto posicion = ((Aplicacion) actividad.getApplication())
              .posicionActual;
      if (!posicion.equals(GeoPunto.SIN_POSICION)) {
         Lugar lugar = lugares.elemento(id);
         lugar.setPosicion(posicion);
         lugares.actualiza(id, lugar);
      }
      Intent i = new Intent(actividad, EdicionLugarActivity.class);
      i.putExtra("_id", id);
      actividad.startActivity(i);
   }

   // ---------------------------------------------------------------
   // INTENCIONES
   // ---------------------------------------------------------------

   public void compartir(Lugar lugar) {
      Intent i = new Intent(Intent.ACTION_SEND);
      i.setType("text/plain");
      i.putExtra(Intent.EXTRA_TEXT, lugar.getNombre() + " - " + lugar.getUrl());
      actividad.startActivity(i);
   }

   // Reemplaza estos métodos en CasosUsoLugar.java

   // Reemplaza estos métodos en CasosUsoLugar.java

   public void verPgWeb(Lugar lugar) {
      String url = lugar.getUrl();

      // Validar que la URL no esté vacía
      if (url == null || url.trim().isEmpty()) {
         Toast.makeText(actividad, "No hay URL configurada", Toast.LENGTH_SHORT).show();
         return;
      }

      // Agregar http:// si no tiene protocolo
      if (!url.startsWith("http://") && !url.startsWith("https://")) {
         url = "http://" + url;
      }

      try {
         actividad.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
      } catch (Exception e) {
         Toast.makeText(actividad, "No se puede abrir la URL", Toast.LENGTH_SHORT).show();
      }
   }

   public void llamarTelefono(Lugar lugar) {
      if (lugar.getTelefono() == 0) {
         Toast.makeText(actividad, "No hay teléfono configurado", Toast.LENGTH_SHORT).show();
         return;
      }

      try {
         actividad.startActivity(new Intent(Intent.ACTION_DIAL,
                 Uri.parse("tel:" + lugar.getTelefono())));
      } catch (Exception e) {
         Toast.makeText(actividad, "No se puede realizar la llamada", Toast.LENGTH_SHORT).show();
      }
   }

   public final void verMapa(Lugar lugar) {
      try {
         Uri uri;
         GeoPunto posicion = lugar.getPosicion();

         // Si tiene coordenadas válidas (no es 0,0 ni SIN_POSICION)
         if (posicion != null && posicion != GeoPunto.SIN_POSICION &&
                 (posicion.getLatitud() != 0.0 || posicion.getLongitud() != 0.0)) {
            double lat = posicion.getLatitud();
            double lon = posicion.getLongitud();
            // Usar coordenadas directamente con etiqueta
            uri = Uri.parse("geo:" + lat + "," + lon + "?q=" + lat + "," + lon + "(" + Uri.encode(lugar.getNombre()) + ")");
         } else {
            // Si no tiene coordenadas, buscar por dirección
            String direccion = lugar.getDireccion();
            if (direccion == null || direccion.trim().isEmpty()) {
               Toast.makeText(actividad, "No hay ubicación configurada", Toast.LENGTH_SHORT).show();
               return;
            }
            // Usar búsqueda por texto
            uri = Uri.parse("geo:0,0?q=" + Uri.encode(direccion));
         }

         actividad.startActivity(new Intent(Intent.ACTION_VIEW, uri));
      } catch (Exception e) {
         Toast.makeText(actividad, "No se puede abrir el mapa", Toast.LENGTH_SHORT).show();
         e.printStackTrace();
      }
   }

   // ---------------------------------------------------------------
   // FOTOGRAFÍAS
   // ---------------------------------------------------------------

   public void ponerDeGaleria(int codigoSolicitud) {
      Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
      i.addCategory(Intent.CATEGORY_OPENABLE);
      i.setType("image/*");
      i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      i.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

      if (fragment != null)
         fragment.startActivityForResult(i, codigoSolicitud);
      else actividad.startActivityForResult(i, codigoSolicitud);
   }

   public void ponerFoto(int pos, String uri, ImageView imageView) {
      Lugar lugar = adaptador.lugarPosicion(pos);
      lugar.setFoto(uri);
      visualizarFoto(lugar, imageView);
      actualizaPosLugar(pos, lugar);
   }

   public void visualizarFoto(Lugar lugar, ImageView imageView) {
      if (lugar.getFoto() != null && !lugar.getFoto().isEmpty()) {
         imageView.setImageBitmap(reduceBitmap(actividad, lugar.getFoto(), 1024, 1024));
      } else {
         imageView.setImageBitmap(null);
      }
   }

   public Uri tomarFoto(int codigoSolicitud) {
      try {
         Uri uriUltimaFoto;
         File file = File.createTempFile(
                 "img_" + (System.currentTimeMillis() / 1000), ".jpg",
                 actividad.getExternalFilesDir(Environment.DIRECTORY_PICTURES));

         if (Build.VERSION.SDK_INT >= 24) {
            uriUltimaFoto = FileProvider.getUriForFile(
                    actividad, "com.example.mislugares.fileprovider", file);
         } else {
            uriUltimaFoto = Uri.fromFile(file);
         }

         Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
         i.putExtra(MediaStore.EXTRA_OUTPUT, uriUltimaFoto);
         i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

         if (fragment != null)
            fragment.startActivityForResult(i, codigoSolicitud);
         else actividad.startActivityForResult(i, codigoSolicitud);

         return uriUltimaFoto;
      } catch (IOException ex) {
         Toast.makeText(actividad, "Error al crear fichero de imagen", Toast.LENGTH_LONG).show();
         return null;
      }
   }

   // ---------------------------------------------------------------
   // REDUCCIÓN DE BITMAP (CORREGIDA)
   // ---------------------------------------------------------------

   private Bitmap reduceBitmap(Context contexto, String uriStr, int maxAncho, int maxAlto) {
      InputStream input = null;
      try {
         Uri uri = Uri.parse(uriStr);

         if ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) {
            input = new URL(uriStr).openStream();
         } else {
            // CORRECCIÓN: Tomar permisos persistentes si es necesario
            // pero NO otorgar permisos manualmente
            try {
               contexto.getContentResolver().takePersistableUriPermission(
                       uri,
                       Intent.FLAG_GRANT_READ_URI_PERMISSION
               );
            } catch (SecurityException e) {
               // El permiso ya fue tomado anteriormente o no es necesario
            }

            input = contexto.getContentResolver().openInputStream(uri);
         }

         if (input == null) {
            Toast.makeText(contexto, "No se pudo abrir la imagen", Toast.LENGTH_SHORT).show();
            return null;
         }

         // Obtener dimensiones
         final BitmapFactory.Options options = new BitmapFactory.Options();
         options.inJustDecodeBounds = true;
         BitmapFactory.decodeStream(input, null, options);

         // Cerrar el stream y reabrirlo
         input.close();

         // Reabrir para decodificar
         if ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) {
            input = new URL(uriStr).openStream();
         } else {
            input = contexto.getContentResolver().openInputStream(uri);
         }

         // Calcular factor de reducción
         options.inSampleSize = Math.max(1, (int) Math.max(
                 Math.ceil((double) options.outWidth / maxAncho),
                 Math.ceil((double) options.outHeight / maxAlto)
         ));
         options.inJustDecodeBounds = false;

         Bitmap bitmap = BitmapFactory.decodeStream(input, null, options);
         if (bitmap == null) {
            Toast.makeText(contexto, "No se pudo decodificar la imagen", Toast.LENGTH_SHORT).show();
         }
         return bitmap;

      } catch (FileNotFoundException e) {
         Toast.makeText(contexto, "Fichero o recurso no encontrado", Toast.LENGTH_LONG).show();
         e.printStackTrace();
         return null;
      } catch (IOException e) {
         Toast.makeText(contexto, "Error accediendo a imagen", Toast.LENGTH_LONG).show();
         e.printStackTrace();
         return null;
      } finally {
         try {
            if (input != null) input.close();
         } catch (IOException ignored) {}
      }
   }
}
