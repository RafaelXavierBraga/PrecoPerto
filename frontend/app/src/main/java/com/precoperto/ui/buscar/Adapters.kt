package com.precoperto.ui.buscar

import android.view.*
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.*
import com.precoperto.R
import com.precoperto.model.Produto
import com.precoperto.util.LocationHelper

/**
 * Adapter dos resultados da busca. Cada item é um produto em um supermercado,
 * exibindo supermercado, embalagem, distância, data e preço. O menor preço é
 * destacado em verde e o mais próximo em azul, calculados sobre a lista atual.
 */
class ProdutoAdapter : ListAdapter<Produto, ProdutoAdapter.ViewHolder>(ProdutoDiff()) {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: LinearLayout = view.findViewById(R.id.cardRoot)
        val iniciais: TextView = view.findViewById(R.id.textIniciais)
        val supermercado: TextView = view.findViewById(R.id.textSupermercado)
        val produto: TextView = view.findViewById(R.id.textProduto)
        val info: TextView = view.findViewById(R.id.textInfo)
        val valor: TextView = view.findViewById(R.id.textValor)
        val tag: TextView = view.findViewById(R.id.textTag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_produto, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val ctx = holder.itemView.context

        // Identifica o menor preço e o mais próximo na lista atual para destacar.
        val lista = currentList
        val idMenorPreco = lista.minByOrNull { it.preco }?.id
        val idMaisProximo = lista
            .filter { it.distanciaMetros != null }
            .minByOrNull { it.distanciaMetros!! }?.id

        holder.supermercado.text = item.supermercadoNome
        holder.iniciais.text = iniciais(item.supermercadoNome)

        val marcaTxt = item.marca?.let { " · $it" } ?: ""
        holder.produto.text = "${item.nome}$marcaTxt · ${item.descricaoEmbalagem()}"

        val distanciaTxt = item.distanciaMetros?.let { LocationHelper.formatarDistancia(it) } ?: "—"
        val dataTxt = item.atualizadoEm?.let { " · ${formatarData(it)}" } ?: ""
        val cbTxt = " · R$ %.2f/%s".format(item.precoPorUnidadeBase(), item.rotuloUnidadeBase())
        holder.info.text = "$distanciaTxt$dataTxt$cbTxt"

        holder.valor.text = "R$ %.2f".format(item.preco)

        when (item.id) {
            idMenorPreco -> {
                holder.card.setBackgroundResource(R.drawable.bg_card_green)
                holder.valor.setTextColor(ContextCompat.getColor(ctx, R.color.green_primary))
                holder.tag.visibility = View.VISIBLE
                holder.tag.text = ctx.getString(R.string.tag_menor_preco)
                holder.tag.setBackgroundResource(R.drawable.bg_tag_green)
            }
            idMaisProximo -> {
                holder.card.setBackgroundResource(R.drawable.bg_card_blue)
                holder.valor.setTextColor(ContextCompat.getColor(ctx, R.color.blue_primary))
                holder.tag.visibility = View.VISIBLE
                holder.tag.text = ctx.getString(R.string.tag_mais_proximo)
                holder.tag.setBackgroundResource(R.drawable.bg_tag_blue)
            }
            else -> {
                holder.card.setBackgroundResource(R.drawable.bg_card_normal)
                holder.valor.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
                holder.tag.visibility = View.GONE
            }
        }
    }

    private fun iniciais(nome: String): String =
        nome.trim().split(" ").filter { it.isNotBlank() }
            .take(2).joinToString("") { it.first().uppercase() }

    /** Converte "2026-01-15T13:48:00" para algo curto como "15/01". */
    private fun formatarData(iso: String): String = try {
        val dataParte = iso.substringBefore("T")
        val partes = dataParte.split("-")
        if (partes.size == 3) "${partes[2]}/${partes[1]}" else dataParte
    } catch (e: Exception) {
        iso
    }

    class ProdutoDiff : DiffUtil.ItemCallback<Produto>() {
        override fun areItemsTheSame(a: Produto, b: Produto) = a.id == b.id
        override fun areContentsTheSame(a: Produto, b: Produto) = a == b
    }
}
